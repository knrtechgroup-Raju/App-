package com.example.safety

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.util.Base64
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CapturedMirrorFrame(
    val base64Jpeg: String,
    val width: Int,
    val height: Int,
    val capturedAtText: String
)

object ChildScreenMirrorController {
    private val _isMirroring = MutableStateFlow(false)
    val isMirroring: StateFlow<Boolean> = _isMirroring.asStateFlow()

    private val _latestFrame = MutableStateFlow<CapturedMirrorFrame?>(null)
    val latestFrame: StateFlow<CapturedMirrorFrame?> = _latestFrame.asStateFlow()

    private val _mirrorStatus = MutableStateFlow("Standby")
    val mirrorStatus: StateFlow<String> = _mirrorStatus.asStateFlow()

    internal fun updateRunning(running: Boolean, status: String) {
        _isMirroring.value = running
        _mirrorStatus.value = status
        if (!running) {
            _latestFrame.value = null
        }
    }

    internal fun emitFrame(frame: CapturedMirrorFrame) {
        _latestFrame.value = frame
    }
}

/**
 * Foreground MediaProjection service compliant with Android 14/15/16 requirements.
 * Captures real screen frames after explicit system consent and streams lightweight
 * JPEG snapshots to ChildScreenMirrorController for Parent screen mirror viewing.
 */
class ChildScreenMirrorService : Service() {

    companion object {
        const val ACTION_START = "com.example.safety.action.START_MIRROR"
        const val ACTION_STOP = "com.example.safety.action.STOP_MIRROR"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"
        private const val CHANNEL_ID = "walk_suraksha_screen_mirror"
        private const val NOTIFICATION_ID = 4108

        fun startMirroring(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, ChildScreenMirrorService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopMirroring(context: Context) {
            val intent = Intent(context, ChildScreenMirrorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null
    private var captureActive = false

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            stopCaptureInternal("Screen Mirror stopped")
            stopSelf()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCaptureInternal("Stopped by user")
            stopSelf()
            return START_NOT_STICKY
        }

        ensureNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
            ?: Activity.RESULT_CANCELED
        val resultData: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }

        if (resultCode != Activity.RESULT_OK || resultData == null) {
            stopCaptureInternal("Screen capture permission not granted")
            stopSelf()
            return START_NOT_STICKY
        }

        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        val projection = manager?.getMediaProjection(resultCode, resultData)
        if (projection == null) {
            stopCaptureInternal("MediaProjection unavailable")
            stopSelf()
            return START_NOT_STICKY
        }

        stopCaptureInternal("Restarting mirror")
        mediaProjection = projection
        projection.registerCallback(projectionCallback, Handler(Looper.getMainLooper()))
        startVirtualDisplayCapture(projection)
        return START_NOT_STICKY
    }

    private fun startVirtualDisplayCapture(projection: MediaProjection) {
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val (fullWidth, fullHeight, densityDpi) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            val dpi = resources.displayMetrics.densityDpi
            Triple(bounds.width().coerceAtLeast(360), bounds.height().coerceAtLeast(640), dpi)
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            Triple(metrics.widthPixels.coerceAtLeast(360), metrics.heightPixels.coerceAtLeast(640), metrics.densityDpi)
        }

        val targetWidth = 360
        val aspect = fullHeight.toFloat() / fullWidth.toFloat()
        val targetHeight = (targetWidth * aspect).toInt().coerceIn(480, 800)

        val thread = HandlerThread("ScreenMirrorCaptureThread").apply { start() }
        captureThread = thread
        val handler = Handler(thread.looper)
        captureHandler = handler

        val reader = ImageReader.newInstance(targetWidth, targetHeight, PixelFormat.RGBA_8888, 2)
        imageReader = reader

        virtualDisplay = projection.createVirtualDisplay(
            "WalkSurakshaChildMirror",
            targetWidth,
            targetHeight,
            densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            handler
        )

        captureActive = true
        ChildScreenMirrorController.updateRunning(true, "Live Screen Mirror Active")
        scheduleNextFrameCapture(targetWidth, targetHeight)
    }

    private fun scheduleNextFrameCapture(targetWidth: Int, targetHeight: Int) {
        if (!captureActive) return
        captureHandler?.postDelayed({
            if (!captureActive) return@postDelayed
            captureSingleFrame(targetWidth, targetHeight)
            scheduleNextFrameCapture(targetWidth, targetHeight)
        }, 2400L)
    }

    private fun captureSingleFrame(targetWidth: Int, targetHeight: Int) {
        val reader = imageReader ?: return
        val image = try {
            reader.acquireLatestImage()
        } catch (_: Exception) {
            null
        } ?: return

        try {
            val plane = image.planes.firstOrNull() ?: return
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * targetWidth
            val paddedWidth = targetWidth + (rowPadding / pixelStride).coerceAtLeast(0)

            val rawBitmap = Bitmap.createBitmap(paddedWidth, targetHeight, Bitmap.Config.ARGB_8888)
            rawBitmap.copyPixelsFromBuffer(buffer)

            val croppedBitmap = if (paddedWidth != targetWidth) {
                Bitmap.createBitmap(rawBitmap, 0, 0, targetWidth, targetHeight)
            } else {
                rawBitmap
            }

            val baos = ByteArrayOutputStream()
            croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 42, baos)
            if (croppedBitmap !== rawBitmap) {
                rawBitmap.recycle()
            }
            croppedBitmap.recycle()

            val encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            val timeText = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date())
            ChildScreenMirrorController.emitFrame(
                CapturedMirrorFrame(
                    base64Jpeg = encoded,
                    width = targetWidth,
                    height = targetHeight,
                    capturedAtText = timeText
                )
            )
        } catch (_: Exception) {
            // Skip frame safely on transient Surface resize
        } finally {
            image.close()
        }
    }

    private fun stopCaptureInternal(statusText: String) {
        captureActive = false
        captureHandler?.removeCallbacksAndMessages(null)
        captureHandler = null
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { mediaProjection?.unregisterCallback(projectionCallback) }
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        runCatching { captureThread?.quitSafely() }
        captureThread = null
        ChildScreenMirrorController.updateRunning(false, statusText)
    }

    override fun onDestroy() {
        stopCaptureInternal("Mirror Stopped")
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Child Screen Mirror",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Active when sharing live child screen to Parent device"
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ChildScreenMirrorService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Walk & Suraksha • Screen Mirror Live")
            .setContentText("Parent device can view live screen & app safety status")
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Stop Mirror", stopIntent)
            .build()
    }
}
