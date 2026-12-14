package com.example.data

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppControlMode(val label: String, val teluguLabel: String) {
    ALLOW("Allow", "అనుమతి"),
    LIMIT("Time Limit", "సమయ పరిమితి"),
    BLOCK("Blocked", "బ్లాక్");

    companion object {
        fun fromRaw(raw: String?): AppControlMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ALLOW
    }
}

enum class MonitoredAppCategory(
    val id: String,
    val displayName: String,
    val teluguSubtitle: String,
    val packages: List<String>
) {
    YOUTUBE(
        id = "youtube",
        displayName = "YouTube & Shorts",
        teluguSubtitle = "YouTube, YouTube Kids",
        packages = listOf("com.google.android.youtube", "com.google.android.apps.youtube.kids")
    ),
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram Reels",
        teluguSubtitle = "Instagram App & Reels",
        packages = listOf("com.instagram.android")
    ),
    WHATSAPP(
        id = "whatsapp",
        displayName = "WhatsApp Chats",
        teluguSubtitle = "WhatsApp & Business",
        packages = listOf("com.whatsapp", "com.whatsapp.w4b")
    ),
    PLAYSTORE(
        id = "playstore",
        displayName = "Google Play Store",
        teluguSubtitle = "Play Store Apps & Installs",
        packages = listOf("com.android.vending")
    ),
    BROWSERS(
        id = "browsers",
        displayName = "Chrome & Other Sites",
        teluguSubtitle = "Browsers & Web Sites",
        packages = listOf(
            "com.android.chrome",
            "org.mozilla.firefox",
            "com.sec.android.app.sbrowser",
            "com.opera.browser"
        )
    ),
    GAMES(
        id = "games",
        displayName = "Online Games",
        teluguSubtitle = "Free Fire, BGMI, Roblox, Ludo",
        packages = listOf(
            "com.dts.freefireth",
            "com.dts.freefiremax",
            "com.pubg.imobile",
            "com.roblox.client",
            "com.supercell.clashofclans",
            "com.kiloo.subwaysurf",
            "com.ludo.king"
        )
    );

    companion object {
        fun categoryForPackage(pkg: String): MonitoredAppCategory? =
            entries.firstOrNull { pkg in it.packages }
    }
}

@Immutable
data class ParentalPolicyState(
    val guardEnabled: Boolean = true,
    val bedtimeLockEnabled: Boolean = false,
    val safeWebFilterEnabled: Boolean = true,
    val parentPin: String = "1234",
    val youtubeMode: AppControlMode = AppControlMode.LIMIT,
    val youtubeLimitMinutes: Int = 45,
    val instagramMode: AppControlMode = AppControlMode.BLOCK,
    val instagramLimitMinutes: Int = 30,
    val whatsappMode: AppControlMode = AppControlMode.ALLOW,
    val whatsappLimitMinutes: Int = 60,
    val playstoreMode: AppControlMode = AppControlMode.ALLOW,
    val playstoreLimitMinutes: Int = 20,
    val browsersMode: AppControlMode = AppControlMode.LIMIT,
    val browsersLimitMinutes: Int = 30,
    val gamesMode: AppControlMode = AppControlMode.BLOCK,
    val gamesLimitMinutes: Int = 30,
    val blockedSites: List<String> = listOf(
        "youtube.com",
        "instagram.com",
        "poki.com",
        "crazygames.com",
        "roblox.com"
    )
) {
    fun modeFor(category: MonitoredAppCategory): AppControlMode = when (category) {
        MonitoredAppCategory.YOUTUBE -> youtubeMode
        MonitoredAppCategory.INSTAGRAM -> instagramMode
        MonitoredAppCategory.WHATSAPP -> whatsappMode
        MonitoredAppCategory.PLAYSTORE -> playstoreMode
        MonitoredAppCategory.BROWSERS -> browsersMode
        MonitoredAppCategory.GAMES -> gamesMode
    }

    fun limitFor(category: MonitoredAppCategory): Int = when (category) {
        MonitoredAppCategory.YOUTUBE -> youtubeLimitMinutes
        MonitoredAppCategory.INSTAGRAM -> instagramLimitMinutes
        MonitoredAppCategory.WHATSAPP -> whatsappLimitMinutes
        MonitoredAppCategory.PLAYSTORE -> playstoreLimitMinutes
        MonitoredAppCategory.BROWSERS -> browsersLimitMinutes
        MonitoredAppCategory.GAMES -> gamesLimitMinutes
    }

    fun withCategoryRule(
        category: MonitoredAppCategory,
        mode: AppControlMode,
        limitMinutes: Int
    ): ParentalPolicyState = when (category) {
        MonitoredAppCategory.YOUTUBE -> copy(youtubeMode = mode, youtubeLimitMinutes = limitMinutes)
        MonitoredAppCategory.INSTAGRAM -> copy(instagramMode = mode, instagramLimitMinutes = limitMinutes)
        MonitoredAppCategory.WHATSAPP -> copy(whatsappMode = mode, whatsappLimitMinutes = limitMinutes)
        MonitoredAppCategory.PLAYSTORE -> copy(playstoreMode = mode, playstoreLimitMinutes = limitMinutes)
        MonitoredAppCategory.BROWSERS -> copy(browsersMode = mode, browsersLimitMinutes = limitMinutes)
        MonitoredAppCategory.GAMES -> copy(gamesMode = mode, gamesLimitMinutes = limitMinutes)
    }
}

@Immutable
data class AppCategoryUsageSnapshot(
    val category: MonitoredAppCategory,
    val todayMinutes: Int = 0,
    val installedCount: Int = 0,
    val isViolation: Boolean = false,
    val statusText: String = "Allowed"
)

@Immutable
data class DeviceUsageInspection(
    val hasUsagePermission: Boolean = false,
    val activeForegroundLabel: String = "Walk & Suraksha",
    val activeForegroundPackage: String = "",
    val blockedAlertText: String = "",
    val categoryUsage: List<AppCategoryUsageSnapshot> = emptyList()
)

@Immutable
data class ScreenMirrorLiveState(
    val isLocalMirrorActive: Boolean = false,
    val isRemoteMirrorActive: Boolean = false,
    val childName: String = "",
    val activeAppLabel: String = "Standby",
    val activePackage: String = "",
    val blockedAlertText: String = "",
    val frameBase64: String = "",
    val frameWidth: Int = 0,
    val frameHeight: Int = 0,
    val lastUpdatedText: String = ""
)

@Keep
@IgnoreExtraProperties
data class ParentalPolicyRecord(
    val groupCode: String = "",
    val updatedByUid: String = "",
    val parentName: String = "",
    val guardEnabled: Boolean = true,
    val bedtimeLockEnabled: Boolean = false,
    val safeWebFilterEnabled: Boolean = true,
    val youtubeMode: String = AppControlMode.LIMIT.name,
    val youtubeLimitMinutes: Int = 45,
    val instagramMode: String = AppControlMode.BLOCK.name,
    val instagramLimitMinutes: Int = 30,
    val whatsappMode: String = AppControlMode.ALLOW.name,
    val whatsappLimitMinutes: Int = 60,
    val playstoreMode: String = AppControlMode.ALLOW.name,
    val playstoreLimitMinutes: Int = 20,
    val browsersMode: String = AppControlMode.LIMIT.name,
    val browsersLimitMinutes: Int = 30,
    val gamesMode: String = AppControlMode.BLOCK.name,
    val gamesLimitMinutes: Int = 30,
    val blockedSites: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChildScreenMirrorRecord(
    val groupCode: String = "",
    val updatedByUid: String = "",
    val childName: String = "",
    val activeAppLabel: String = "",
    val activePackage: String = "",
    val blockedAlertText: String = "",
    val isMirroring: Boolean = false,
    val frameBase64: String = "",
    val frameWidth: Int = 0,
    val frameHeight: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
