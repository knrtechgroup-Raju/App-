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

@Immutable
data class KidsSafeZone(
    val id: String,
    val name: String,
    val address: String,
    val radiusMeters: Int = 250,
    val isActive: Boolean = true
)

@Immutable
data class PlayStoreAppRule(
    val packageName: String,
    val appName: String,
    val category: String,
    val mode: AppControlMode,
    val limitMinutes: Int = 30,
    val usedTodayMinutes: Int = 0,
    val linkedCategory: MonitoredAppCategory? = null
)

@Immutable
data class BlockedNumberRule(
    val id: String,
    val number: String,
    val label: String,
    val reason: String,
    val blockedHits: Int = 1
)

enum class MessageSafetyAlertKind(
    val title: String,
    val description: String
) {
    UNKNOWN_NUMBER(
        title = "Unknown Number Alert",
        description = "Flags messages or pings from unsaved numbers without reading chat body"
    ),
    SCAM_LINK(
        title = "Scam Link Alert",
        description = "Detects suspicious phishing/lottery URLs in notification metadata only"
    ),
    BAD_WORDS(
        title = "Bad Words Alert",
        description = "On-device keyword safety check — zero message text stored or shared"
    )
}

@Immutable
data class MessageSafetyAlertToggle(
    val kind: MessageSafetyAlertKind,
    val isEnabled: Boolean = true,
    val alertsToday: Int = 0
)

object KidsGuardCatalog {
    fun defaultSafeZones(): List<KidsSafeZone> = listOf(
        KidsSafeZone(
            id = "zone_home",
            name = "Home",
            address = "123 Green Valley, Sector 12",
            radiusMeters = 250,
            isActive = true
        ),
        KidsSafeZone(
            id = "zone_school",
            name = "School",
            address = "Sunrise School",
            radiusMeters = 300,
            isActive = true
        )
    )

    fun defaultPlayStoreApps(): List<PlayStoreAppRule> = listOf(
        PlayStoreAppRule("com.google.android.youtube", "YouTube", "Video", AppControlMode.LIMIT, 45, 22, MonitoredAppCategory.YOUTUBE),
        PlayStoreAppRule("com.google.android.apps.youtube.kids", "YouTube Kids", "Kids Video", AppControlMode.ALLOW, 60, 18, MonitoredAppCategory.YOUTUBE),
        PlayStoreAppRule("com.instagram.android", "Instagram", "Social", AppControlMode.BLOCK, 0, 0, MonitoredAppCategory.INSTAGRAM),
        PlayStoreAppRule("com.snapchat.android", "Snapchat", "Social", AppControlMode.BLOCK, 0, 0, null),
        PlayStoreAppRule("com.whatsapp", "WhatsApp", "Messaging", AppControlMode.ALLOW, 45, 14, MonitoredAppCategory.WHATSAPP),
        PlayStoreAppRule("com.android.chrome", "Google Chrome", "Browser", AppControlMode.LIMIT, 30, 12, MonitoredAppCategory.BROWSERS),
        PlayStoreAppRule("com.android.vending", "Google Play Store", "Store", AppControlMode.BLOCK, 0, 0, MonitoredAppCategory.PLAYSTORE),
        PlayStoreAppRule("com.dts.freefiremax", "Free Fire MAX", "Games", AppControlMode.BLOCK, 0, 0, MonitoredAppCategory.GAMES),
        PlayStoreAppRule("com.pubg.imobile", "BGMI", "Games", AppControlMode.BLOCK, 0, 0, MonitoredAppCategory.GAMES),
        PlayStoreAppRule("com.roblox.client", "Roblox", "Games", AppControlMode.BLOCK, 0, 0, MonitoredAppCategory.GAMES),
        PlayStoreAppRule("com.kiloo.subwaysurf", "Subway Surfers", "Games", AppControlMode.ALLOW, 20, 10, MonitoredAppCategory.GAMES),
        PlayStoreAppRule("com.ludo.king", "Ludo King", "Games", AppControlMode.ALLOW, 20, 8, MonitoredAppCategory.GAMES),
        PlayStoreAppRule("com.supercell.clashofclans", "Clash of Clans", "Games", AppControlMode.BLOCK, 0, 0, MonitoredAppCategory.GAMES),
        PlayStoreAppRule("com.netflix.mediaclient", "Netflix", "Streaming", AppControlMode.BLOCK, 0, 0, null),
        PlayStoreAppRule("com.spotify.music", "Spotify", "Music", AppControlMode.ALLOW, 30, 11, null),
        PlayStoreAppRule("com.discord", "Discord", "Chat", AppControlMode.BLOCK, 0, 0, null),
        PlayStoreAppRule("com.zhiliaoapp.musically", "Short Video Reels", "Social", AppControlMode.BLOCK, 0, 0, null),
        PlayStoreAppRule("com.duolingo", "Duolingo", "Education", AppControlMode.ALLOW, 60, 16, null),
        PlayStoreAppRule("org.khanacademy.android", "Khan Academy Kids", "Education", AppControlMode.ALLOW, 60, 24, null)
    )

    fun defaultBlockedNumbers(): List<BlockedNumberRule> = listOf(
        BlockedNumberRule("blk_1", "+91 98210 44102", "Suspected Tele-Scam", "Loan & OTP Spam", 9),
        BlockedNumberRule("blk_2", "+91 70112 88934", "Unknown Prize Caller", "Lottery Scam Flagged", 6),
        BlockedNumberRule("blk_3", "+91 88400 19271", "Auto-Blocked Robocall", "Unverified Caller ID", 5),
        BlockedNumberRule("blk_4", "+91 91234 55019", "Parent Blocked Contact", "Manual Parent Rule", 3)
    )

    fun defaultMessageSafetyAlerts(): List<MessageSafetyAlertToggle> = listOf(
        MessageSafetyAlertToggle(MessageSafetyAlertKind.UNKNOWN_NUMBER, isEnabled = true, alertsToday = 0),
        MessageSafetyAlertToggle(MessageSafetyAlertKind.SCAM_LINK, isEnabled = true, alertsToday = 0),
        MessageSafetyAlertToggle(MessageSafetyAlertKind.BAD_WORDS, isEnabled = true, alertsToday = 0)
    )
}

