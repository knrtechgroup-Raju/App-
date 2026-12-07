package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GpsPoint
import com.example.data.GpsWalkMode
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private val TileFallbackSatellite = Color(0xFF102027)
private val TileFallbackStandard = Color(0xFFEAF4EC)
private val MapAttributionBg = Color(0xCCFFFFFF)

/**
 * In-memory + disk-cached Slippy Tile loader supporting:
 * - Satellite imagery (Esri World Imagery, no API key required)
 * - Standard street map (Carto Voyager + OpenStreetMap fallback, no API key required)
 */
private object NativeTileCache {
    private val memoryCache = object : LruCache<String, ImageBitmap>(140) {}
    private val inFlightKeys: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())
    private val failedTimestamps = Collections.synchronizedMap(mutableMapOf<String, Long>())

    fun getCached(key: String): ImageBitmap? = memoryCache.get(key)

    fun isInFlightOrRecentlyFailed(key: String): Boolean {
        if (inFlightKeys.contains(key)) return true
        val failedAt = failedTimestamps[key] ?: return false
        return System.currentTimeMillis() - failedAt < 15_000L
    }

    suspend fun fetchTile(
        context: Context,
        isSatellite: Boolean,
        z: Int,
        x: Int,
        y: Int
    ): ImageBitmap? {
        val style = if (isSatellite) "sat" else "std"
        val key = "${style}_${z}_${x}_${y}"
        memoryCache.get(key)?.let { return it }
        if (isInFlightOrRecentlyFailed(key)) return null

        inFlightKeys.add(key)
        return try {
            withContext(Dispatchers.IO) {
                val diskDir = File(context.cacheDir, "walk_map_tiles")
                if (!diskDir.exists()) diskDir.mkdirs()
                val diskFile = File(diskDir, "$key.tile")

                if (diskFile.exists() && diskFile.length() > 128L) {
                    val bitmap = BitmapFactory.decodeFile(diskFile.absolutePath)?.asImageBitmap()
                    if (bitmap != null) {
                        memoryCache.put(key, bitmap)
                        return@withContext bitmap
                    }
                }

                val urls = if (isSatellite) {
                    listOf(
                        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
                    )
                } else {
                    listOf(
                        "https://basemaps.cartocdn.com/rastertiles/voyager/$z/$y/$x.png",
                        "https://tile.openstreetmap.org/$z/$x/$y.png"
                    )
                }

                for (tileUrl in urls) {
                    val bytes = downloadBytes(tileUrl)
                    if (bytes != null && bytes.size > 128) {
                        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                        if (decoded != null) {
                            runCatching { diskFile.writeBytes(bytes) }
                            memoryCache.put(key, decoded)
                            return@withContext decoded
                        }
                    }
                }
                failedTimestamps[key] = System.currentTimeMillis()
                null
            }
        } finally {
            inFlightKeys.remove(key)
        }
    }

    private fun downloadBytes(rawUrl: String): ByteArray? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 8000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
                setRequestProperty("Accept", "image/png,image/jpeg,image/*")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.use { it.readBytes() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}

private fun latToTileY(lat: Double, n: Int): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * n
}

private fun lngToTileX(lng: Double, n: Int): Double = ((lng + 180.0) / 360.0) * n

private fun tileXYToLatLng(worldX: Double, worldY: Double, n: Int): Pair<Double, Double> {
    val wrappedX = ((worldX % n) + n) % n
    val clampedY = worldY.coerceIn(0.0001, n - 0.0001)
    val lng = (wrappedX / n) * 360.0 - 180.0
    val latRad = atan(sinh(PI * (1.0 - 2.0 * clampedY / n)))
    val lat = Math.toDegrees(latRad)
    return lat to lng
}

/**
 * Interactive crash-free native Compose map rendering real Satellite (Esri World Imagery)
 * and Standard street map tiles (Carto Voyager / OSM) with pan, zoom, route polyline,
 * start marker, and live animated walker/runner marker. Requires zero WebView and zero API key.
 */
@Composable
fun NativeTileMapView(
    points: List<GpsPoint>,
    fallbackCoords: Pair<Double, Double>,
    mode: GpsWalkMode,
    isTracking: Boolean,
    isPaused: Boolean,
    isSatellite: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val activeTarget = points.lastOrNull()?.let { it.latitude to it.longitude } ?: fallbackCoords

    var centerLat by remember { mutableDoubleStateOf(activeTarget.first) }
    var centerLng by remember { mutableDoubleStateOf(activeTarget.second) }
    var zoomLevel by remember { mutableFloatStateOf(16.0f) }
    var followUser by remember { mutableStateOf(true) }
    var tileRevision by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeTarget.first, activeTarget.second, followUser) {
        if (followUser) {
            centerLat = activeTarget.first
            centerLng = activeTarget.second
        }
    }

    val routeColor = if (mode == GpsWalkMode.RUN) SurakshaOrange else SurakshaGreen
    val motionState = when {
        !isTracking || isPaused -> MaleMotionState.STANDING
        mode == GpsWalkMode.RUN -> MaleMotionState.RUNNING
        else -> MaleMotionState.WALKING
    }
    val canvasBg = if (isSatellite) TileFallbackSatellite else TileFallbackStandard

    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
            .background(canvasBg)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (abs(pan.x) > 0.5f || abs(pan.y) > 0.5f) {
                        followUser = false
                    }
                    val newZoom = (zoomLevel + (ln(zoom.toDouble()) / ln(2.0)).toFloat())
                        .coerceIn(4.0f, 18.0f)
                    val z = floor(newZoom).toInt().coerceIn(4, 18)
                    val n = 1 shl z
                    val baseTilePx = with(density) { 256.dp.toPx() }
                    val tileSizePx = baseTilePx * 2f.pow(newZoom - z)

                    val curX = lngToTileX(centerLng, n)
                    val curY = latToTileY(centerLat, n)
                    val nextX = curX - (pan.x / tileSizePx)
                    val nextY = curY - (pan.y / tileSizePx)
                    val (nextLat, nextLng) = tileXYToLatLng(nextX, nextY, n)
                    centerLat = nextLat
                    centerLng = nextLng
                    zoomLevel = newZoom
                }
            }
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val baseTilePx = with(density) { 256.dp.toPx() }

        val z = floor(zoomLevel).toInt().coerceIn(4, 18)
        val n = 1 shl z
        val tileSizePx = baseTilePx * 2f.pow(zoomLevel - z)

        val centerWorldX = lngToTileX(centerLng, n)
        val centerWorldY = latToTileY(centerLat, n)

        val minTileX = floor(centerWorldX - (widthPx / 2f) / tileSizePx).toInt()
        val maxTileX = floor(centerWorldX + (widthPx / 2f) / tileSizePx).toInt()
        val minTileY = floor(centerWorldY - (heightPx / 2f) / tileSizePx).toInt().coerceIn(0, n - 1)
        val maxTileY = floor(centerWorldY + (heightPx / 2f) / tileSizePx).toInt().coerceIn(0, n - 1)

        // Pre-fetch visible tiles for the current viewport and layer
        LaunchedEffect(z, minTileX, maxTileX, minTileY, maxTileY, isSatellite) {
            for (txRaw in minTileX..maxTileX) {
                val tx = ((txRaw % n) + n) % n
                for (ty in minTileY..maxTileY) {
                    val style = if (isSatellite) "sat" else "std"
                    val key = "${style}_${z}_${tx}_${ty}"
                    if (NativeTileCache.getCached(key) == null && !NativeTileCache.isInFlightOrRecentlyFailed(key)) {
                        scope.launch {
                            val loaded = NativeTileCache.fetchTile(context, isSatellite, z, tx, ty)
                            if (loaded != null) {
                                tileRevision++
                            }
                        }
                    }
                }
            }
        }

        // Convert active user location + route points to screen coordinates
        val userWorldX = lngToTileX(activeTarget.second, n)
        val userWorldY = latToTileY(activeTarget.first, n)
        val targetUserScreenX = (widthPx / 2f) + ((userWorldX - centerWorldX) * tileSizePx).toFloat()
        val targetUserScreenY = (heightPx / 2f) + ((userWorldY - centerWorldY) * tileSizePx).toFloat()

        val prevGeo = if (points.size >= 2) points[points.size - 2] else null
        var facingRight by remember { mutableStateOf(true) }
        if (prevGeo != null) {
            val prevScreenX = (widthPx / 2f) + ((lngToTileX(prevGeo.longitude, n) - centerWorldX) * tileSizePx).toFloat()
            val dx = targetUserScreenX - prevScreenX
            if (abs(dx) > 1.5f) {
                facingRight = dx >= 0f
            }
        }

        val animatedUserX by animateFloatAsState(
            targetValue = targetUserScreenX,
            animationSpec = tween(durationMillis = 400),
            label = "tileMapUserX"
        )
        val animatedUserY by animateFloatAsState(
            targetValue = targetUserScreenY,
            animationSpec = tween(durationMillis = 400),
            label = "tileMapUserY"
        )

        val routeScreenPoints = points.map { pt ->
            val sx = (widthPx / 2f) + ((lngToTileX(pt.longitude, n) - centerWorldX) * tileSizePx).toFloat()
            val sy = (heightPx / 2f) + ((latToTileY(pt.latitude, n) - centerWorldY) * tileSizePx).toFloat()
            Offset(sx, sy)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read tileRevision inside DrawScope so newly fetched tiles trigger repaint
            @Suppress("UNUSED_VARIABLE")
            val rev = tileRevision

            val gridColor = if (isSatellite) Color(0xFF1E323A) else Color(0xFFD5E4D8)
            var gx = 48.dp.toPx()
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += 48.dp.toPx()
            }
            var gy = 48.dp.toPx()
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += 48.dp.toPx()
            }

            val style = if (isSatellite) "sat" else "std"
            val tileDstPx = ceil(tileSizePx).toInt() + 1

            for (txRaw in minTileX..maxTileX) {
                val tx = ((txRaw % n) + n) % n
                val leftPx = ((size.width / 2f) + ((txRaw - centerWorldX) * tileSizePx)).roundToInt()
                for (ty in minTileY..maxTileY) {
                    val topPx = ((size.height / 2f) + ((ty - centerWorldY) * tileSizePx)).roundToInt()
                    val tileBitmap = NativeTileCache.getCached("${style}_${z}_${tx}_${ty}")
                    if (tileBitmap != null) {
                        drawImage(
                            image = tileBitmap,
                            dstOffset = IntOffset(leftPx, topPx),
                            dstSize = IntSize(tileDstPx, tileDstPx)
                        )
                    }
                }
            }

            if (routeScreenPoints.size >= 2) {
                val path = Path().apply {
                    moveTo(routeScreenPoints.first().x, routeScreenPoints.first().y)
                    for (i in 1 until routeScreenPoints.size) {
                        lineTo(routeScreenPoints[i].x, routeScreenPoints[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = PureWhite.copy(alpha = 0.85f),
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = path,
                    color = routeColor,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            if (routeScreenPoints.isNotEmpty()) {
                val start = routeScreenPoints.first()
                drawCircle(color = SurakshaOrange, radius = 8.dp.toPx(), center = start)
                drawCircle(color = PureWhite, radius = 3.5.dp.toPx(), center = start)
            }

            // Accuracy / GPS pulse ring at user's live coordinate
            drawCircle(
                color = Color(0xFF0284C7).copy(alpha = 0.22f),
                radius = 22.dp.toPx(),
                center = Offset(animatedUserX, animatedUserY)
            )
            drawCircle(
                color = PureWhite,
                radius = 7.dp.toPx(),
                center = Offset(animatedUserX, animatedUserY)
            )
            drawCircle(
                color = Color(0xFF0284C7),
                radius = 5.dp.toPx(),
                center = Offset(animatedUserX, animatedUserY)
            )
        }

        val markerSize = 44.dp
        val markerSizePx = with(density) { markerSize.toPx() }
        AnimatedMaleCharacter(
            motionState = motionState,
            facingRight = facingRight,
            showMapHalo = isTracking && !isPaused,
            modifier = Modifier
                .size(markerSize)
                .offset {
                    IntOffset(
                        x = (animatedUserX - markerSizePx * 0.5f).roundToInt(),
                        y = (animatedUserY - markerSizePx * 0.92f).roundToInt()
                    )
                }
                .testTag("live_gps_male_marker")
        )

        // Right-side Map Controls: Zoom In (+), Zoom Out (-), Recenter GPS
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.95f),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = { zoomLevel = (zoomLevel + 1f).coerceAtMost(18f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_zoom_in_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = SurakshaGreenDark)
                }
            }
            Surface(
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.95f),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = { zoomLevel = (zoomLevel - 1f).coerceAtLeast(4f) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_zoom_out_button")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = SurakshaGreenDark)
                }
            }
            Surface(
                shape = CircleShape,
                color = if (followUser) SurakshaGreen else PureWhite.copy(alpha = 0.95f),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = {
                        followUser = true
                        centerLat = activeTarget.first
                        centerLng = activeTarget.second
                        if (zoomLevel < 15.5f) zoomLevel = 16.0f
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_recenter_button")
                ) {
                    Icon(
                        Icons.Rounded.MyLocation,
                        contentDescription = "Center on my location",
                        tint = if (followUser) PureWhite else SurakshaGreenDark
                    )
                }
            }
        }

        // Subtle tile attribution badge centered at bottom of map viewport
        Surface(
            color = MapAttributionBg,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
        ) {
            Text(
                text = if (isSatellite) "Satellite • Esri" else "Map • Carto/OSM",
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF37474F),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
