package com.example.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.razorpay.Checkout
import org.json.JSONObject

enum class UpgradePlanOption(
    val id: String,
    val title: String,
    val priceInr: Int,
    val originalPriceInr: Int?,
    val durationLabel: String,
    val badgeText: String,
    val subtitle: String,
    val isFreeTrial: Boolean = false
) {
    FREE_TRIAL(
        id = "free_trial",
        title = "3 Days Free Trial",
        priceInr = 0,
        originalPriceInr = 99,
        durationLabel = "3 Days FREE",
        badgeText = "FREE TRIAL",
        subtitle = "Try all Pro benefits (0 Ads + 2x Coins) free for 3 days",
        isFreeTrial = true
    ),
    MONTHLY(
        id = "monthly",
        title = "Monthly",
        priceInr = 99,
        originalPriceInr = 149,
        durationLabel = "₹99 / month",
        badgeText = "",
        subtitle = "per month"
    ),
    QUARTERLY(
        id = "quarterly",
        title = "Quarterly",
        priceInr = 249,
        originalPriceInr = 297,
        durationLabel = "₹249 / 3 months",
        badgeText = "BEST VALUE",
        subtitle = "₹83/month"
    ),
    YEARLY(
        id = "yearly",
        title = "Yearly",
        priceInr = 799,
        originalPriceInr = 1188,
        durationLabel = "₹799 / year",
        badgeText = "Save 33%",
        subtitle = "₹67/month"
    )
}

enum class PaymentMethodOption(val title: String, val subtitle: String, val razorpayMethod: String) {
    UPI("UPI", "Google Pay / PhonePe / Paytm", "upi"),
    CARD("Card", "Debit / Credit Card", "card"),
    PAYTM_WALLET("Paytm", "Wallet", "wallet"),
    NET_BANKING("More", "Net Banking / QR / Apps", "netbanking"),
    QR_CODE("QR Code", "Scan UPI QR with Any App", "upi")
}

enum class RazorpayKeyMode(val label: String) {
    TEST("Test Key"),
    LIVE("Live Key")
}

enum class NetBankingBank(val displayName: String, val razorpayCode: String) {
    HDFC("HDFC", "HDFC"),
    SBI("SBI", "SBIN"),
    ICICI("ICICI", "ICIC"),
    AXIS("Axis", "UTIB")
}

data class PaymentUiState(
    val isProcessing: Boolean = false,
    val selectedPlan: UpgradePlanOption = UpgradePlanOption.QUARTERLY,
    val selectedMode: RazorpayKeyMode = RazorpayKeyMode.TEST,
    val selectedMethod: PaymentMethodOption = PaymentMethodOption.UPI,
    val showSuccessCelebration: Boolean = false,
    val errorMessage: String? = null,
    val lastPaymentId: String = "",
    val lastMethodLabel: String = "",
    val lastPlanTitle: String = "",
    val testSandboxPrompt: PaymentMethodOption? = null
)

object RazorpayPaymentHelper {
    private const val TAG = "RazorpayPayment"
    const val MERCHANT_VPA = "revinsure@razorpay"
    const val PREMIUM_PRICE_INR = 199
    private const val DEFAULT_SUFFIX = "_DEFAULT_VALUE"

    fun resolveKeyId(mode: RazorpayKeyMode): String {
        val raw = when (mode) {
            RazorpayKeyMode.TEST -> BuildConfig.RAZORPAY_TEST_KEY
            RazorpayKeyMode.LIVE -> BuildConfig.RAZORPAY_LIVE_KEY
        }.trim()
        return if (raw.endsWith(DEFAULT_SUFFIX)) "" else raw
    }

    fun isKeyConfigured(mode: RazorpayKeyMode): Boolean {
        val key = resolveKeyId(mode)
        return when (mode) {
            RazorpayKeyMode.TEST -> key.startsWith("rzp_test_") && key.length >= 14
            RazorpayKeyMode.LIVE -> key.startsWith("rzp_live_") && key.length >= 14
        }
    }

    fun keyStatusLabel(mode: RazorpayKeyMode): String {
        val key = resolveKeyId(mode)
        return if (isKeyConfigured(mode)) {
            "${key.take(9)}••••${key.takeLast(4)} (Ready)"
        } else {
            when (mode) {
                RazorpayKeyMode.TEST -> "Test Key: Set RAZORPAY_TEST_KEY in Secrets (Sandbox Ready)"
                RazorpayKeyMode.LIVE -> "Live Key: Set RAZORPAY_LIVE_KEY in AI Studio Secrets"
            }
        }
    }

    fun preload(context: Context) {
        // Intentionally avoid eager Checkout.preload() which spawns an offscreen Chromium WebView
        // on app launch. Razorpay Checkout initializes on-demand when launchRazorpayCheckout runs.
    }

    fun launchRazorpayCheckout(
        activity: Activity,
        mode: RazorpayKeyMode,
        method: PaymentMethodOption,
        plan: UpgradePlanOption = UpgradePlanOption.MONTHLY,
        upiId: String,
        bankCode: String,
        userName: String,
        userMobile: String,
        userEmail: String?
    ): Result<Unit> {
        val keyId = resolveKeyId(mode)
        if (!isKeyConfigured(mode)) {
            return Result.failure(
                IllegalStateException("Razorpay ${mode.label} not configured in AI Studio Secrets.")
            )
        }
        val payableInr = plan.priceInr.coerceAtLeast(1)
        return try {
            val checkout = Checkout()
            checkout.setKeyID(keyId)

            val prefill = JSONObject().apply {
                put("name", userName.ifBlank { "Walk & Suraksha Member" })
                if (userMobile.matches(Regex("^[0-9]{10}$"))) {
                    put("contact", userMobile)
                }
                if (!userEmail.isNullOrBlank()) {
                    put("email", userEmail)
                }
                put("method", method.razorpayMethod)
                if (method == PaymentMethodOption.UPI && upiId.isNotBlank()) {
                    put("vpa", upiId.trim())
                }
                if (method == PaymentMethodOption.NET_BANKING && bankCode.isNotBlank()) {
                    put("bank", bankCode)
                }
            }

            val options = JSONObject().apply {
                put("name", "Walk & Suraksha - RevInsure")
                put("description", "${plan.title} - ${plan.durationLabel} (0 Ads + 2x Coins)")
                put("currency", "INR")
                put("amount", payableInr * 100)
                put("prefill", prefill)
                put("theme", JSONObject().put("color", "#00A651"))
            }

            checkout.open(activity, options)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Razorpay Checkout", e)
            Result.failure(e)
        }
    }

    fun buildQrUpiUri(
        payeeVpa: String = MERCHANT_VPA,
        amountInr: Int = PREMIUM_PRICE_INR,
        planNote: String = "WalkSuraksha Pro"
    ): String {
        val txnRef = "WSPRO${System.currentTimeMillis() % 10_000_000}"
        val cleanAmt = amountInr.coerceAtLeast(1)
        return Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", payeeVpa.trim().ifBlank { MERCHANT_VPA })
            .appendQueryParameter("pn", "Walk & Suraksha RevInsure")
            .appendQueryParameter("tr", txnRef)
            .appendQueryParameter("tn", planNote)
            .appendQueryParameter("am", "$cleanAmt.00")
            .appendQueryParameter("cu", "INR")
            .build()
            .toString()
    }

    fun buildUpiAppIntent(
        payeeVpa: String,
        amountInr: Int = PREMIUM_PRICE_INR,
        planNote: String = "WalkSuraksha Pro"
    ): Intent {
        val uri = Uri.parse(buildQrUpiUri(payeeVpa, amountInr, planNote))
        return Intent(Intent.ACTION_VIEW, uri)
    }

    fun canLaunchUpiApp(context: Context): Boolean {
        val intent = buildUpiAppIntent(MERCHANT_VPA)
        return intent.resolveActivity(context.packageManager) != null
    }

    fun isUpiActivityResultSuccess(data: Intent?): Boolean {
        val response = data?.getStringExtra("response").orEmpty()
        val status = data?.getStringExtra("Status").orEmpty()
        return response.contains("status=success", ignoreCase = true) ||
            status.equals("SUCCESS", ignoreCase = true)
    }

    fun generateQrMatrix(content: String, size: Int = 33): List<BooleanArray>? {
        return try {
            val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
            List(bitMatrix.height) { y ->
                BooleanArray(bitMatrix.width) { x ->
                    bitMatrix.get(x, y)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "QR generation failed: ${e.message}")
            null
        }
    }

    fun isValidUpiId(upiId: String): Boolean {
        return upiId.trim().matches(Regex("^[a-zA-Z0-9._\\-]{2,48}@[a-zA-Z0-9]{2,24}$"))
    }

    fun isValidCardNumber(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        if (digits.length !in 13..19) return false
        var sum = 0
        var alternate = false
        for (i in digits.length - 1 downTo 0) {
            var n = digits[i] - '0'
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }

    fun isValidExpiryMmYy(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        if (digits.length != 4) return false
        val month = digits.substring(0, 2).toIntOrNull() ?: return false
        val year = digits.substring(2, 4).toIntOrNull() ?: return false
        if (month !in 1..12) return false
        return year >= 25
    }

    fun isValidCvv(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        return digits.length in 3..4
    }
}
