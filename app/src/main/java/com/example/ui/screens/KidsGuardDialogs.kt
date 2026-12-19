package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.BitmapDrawable
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhonelinkSetup
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SmsFailed
import androidx.compose.material.icons.rounded.StopScreenShare
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppControlMode
import com.example.data.BlockedNumberRule
import com.example.data.KidsSafeZone
import com.example.data.MessageSafetyAlertKind
import com.example.data.MessageSafetyAlertToggle
import com.example.data.ParentalControlManager
import com.example.data.ParentalPolicyState
import com.example.data.PlayStoreAppRule
import com.example.data.ScreenMirrorLiveState
import com.example.safety.KidsCallScreeningService
import com.example.safety.KidsGuardProtectionNotifier
import com.example.ui.theme.AccentSosRed
import com.example.ui.theme.AccentSosRedSoft
import com.example.ui.theme.EmeraldProgress
import com.example.ui.theme.ForestGreenBorder
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenMid
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RefGold
import com.example.ui.theme.RefGoldCardBg
import com.example.ui.theme.RefGoldInk
import com.example.ui.theme.SurfaceMuted
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter

@Composable
fun PairDeviceQrDialog(
    familyGroupCode: String,
    childName: String,
    isPaired: Boolean,
    onConfirmPairing: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copiedCode by remember { mutableStateOf(false) }
    val qrPayload = remember(familyGroupCode, childName) {
        "walksuraksha://kidsguard/pair?code=$familyGroupCode&child=${childName}&consent=parent_child"
    }
    val qrBitmap = remember(qrPayload) { generateQrImageBitmap(qrPayload, 420) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = ForestGreenPrimary)
                Text(
                    text = "Pair Parent & Child Phone",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = ForestGreenSoft,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ForestGreenBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldProgress)
                        )
                        Text(
                            text = if (isPaired) "Paired • Connected ($childName's Phone)" else "Ready to Pair",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ForestGreenDeep
                        )
                    }
                }

                if (qrBitmap != null) {
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.dp, ForestGreenPrimary.copy(alpha = 0.25f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(210.dp)
                    ) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "Kids Guard Pairing QR Code",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        )
                    }
                }

                Surface(
                    color = LimeSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LimeBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Pairing Code",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                            Text(
                                text = familyGroupCode,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = ForestGreenDeep
                            )
                        }
                        TextButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Pairing Code", familyGroupCode))
                                copiedCode = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (copiedCode) "Copied" else "Copy")
                        }
                    }
                }

                Text(
                    text = "Scan this QR code from your child's Walk & Suraksha app with mutual awareness. Child phone shows a persistent 'Kids Guard Protection is ON' notification.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmPairing()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Verify Paired", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ForestGreenPrimary)
            }
        }
    )
}

@Composable
fun PlayStoreAppsControlDialog(
    apps: List<PlayStoreAppRule>,
    hasUsagePermission: Boolean,
    onOpenUsageSettings: () -> Unit,
    onUpdateAppRule: (packageName: String, mode: AppControlMode, limitMinutes: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredApps = remember(apps, searchQuery, selectedFilter) {
        apps.filter { app ->
            val matchesSearch = searchQuery.isBlank() ||
                app.appName.contains(searchQuery, ignoreCase = true) ||
                app.category.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Blocked" -> app.mode == AppControlMode.BLOCK
                "Limited" -> app.mode == AppControlMode.LIMIT
                "Allowed" -> app.mode == AppControlMode.ALLOW
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val restrictedCount = apps.count { it.mode != AppControlMode.ALLOW }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(ForestGreenDeep, ForestGreenPrimary)))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Shop, contentDescription = null, tint = LimeBright)
                        Column {
                            Text(
                                text = "All Play Store Apps Control",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = PureWhite
                            )
                            Text(
                                text = "$restrictedCount Apps Restricted • Allow / Block",
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeBright
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Official Android UsageStatsManager Banner
                    Surface(
                        color = if (hasUsagePermission) ForestGreenSoft else RefGoldCardBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (hasUsagePermission) ForestGreenBorder else RefGold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasUsagePermission) {
                                        "Android UsageStatsManager Active"
                                    } else {
                                        "Enable Android Usage Access"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (hasUsagePermission) ForestGreenDeep else RefGoldInk
                                )
                                Text(
                                    text = "Official Android API tracks real app time limits",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            if (!hasUsagePermission) {
                                TextButton(
                                    onClick = onOpenUsageSettings,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Allow", fontWeight = FontWeight.ExtraBold, color = ForestGreenPrimary)
                                }
                            } else {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldProgress)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search Play Store apps (YouTube, Roblox...)",
                                color = InkSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ForestGreenPrimary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary,
                            focusedBorderColor = ForestGreenPrimary,
                            unfocusedBorderColor = ForestGreenBorder,
                            cursorColor = ForestGreenPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playstore_apps_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Allowed", "Blocked").forEach { tab ->
                            val isTabSelected = selectedFilter == tab
                            FilterChip(
                                selected = isTabSelected,
                                onClick = { selectedFilter = tab },
                                label = {
                                    Text(
                                        text = tab,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTabSelected) ForestGreenDeep else InkPrimary
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = PureWhite,
                                    labelColor = InkPrimary,
                                    selectedContainerColor = LimeBright,
                                    selectedLabelColor = ForestGreenDeep
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isTabSelected,
                                    borderColor = ForestGreenBorder,
                                    selectedBorderColor = LimeBright,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.dp
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        filteredApps.forEach { app ->
                            PlayStoreAppRuleRow(
                                app = app,
                                onModeChanged = { newMode ->
                                    val defaultLimit = if (newMode == AppControlMode.LIMIT && app.limitMinutes <= 0) 30 else app.limitMinutes
                                    onUpdateAppRule(app.packageName, newMode, defaultLimit)
                                },
                                onLimitChanged = { mins ->
                                    onUpdateAppRule(app.packageName, AppControlMode.LIMIT, mins)
                                }
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Save App Controls", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayStoreAppRuleRow(
    app: PlayStoreAppRule,
    onModeChanged: (AppControlMode) -> Unit,
    onLimitChanged: (Int) -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.2.dp,
            color = when (app.mode) {
                AppControlMode.BLOCK -> AccentSosRed.copy(alpha = 0.4f)
                AppControlMode.LIMIT -> RefGold.copy(alpha = 0.7f)
                AppControlMode.ALLOW -> ForestGreenBorder
            }
        ),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OriginalAppLogoBadge(
                    packageName = app.packageName,
                    appName = app.appName,
                    category = app.category
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.category} • ${app.usedTodayMinutes}m used today",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (app.mode) {
                        AppControlMode.ALLOW -> ForestGreenSoft
                        AppControlMode.LIMIT -> RefGoldCardBg
                        AppControlMode.BLOCK -> AccentSosRedSoft
                    },
                    border = BorderStroke(
                        0.8.dp,
                        when (app.mode) {
                            AppControlMode.ALLOW -> ForestGreenBorder
                            AppControlMode.LIMIT -> RefGold
                            AppControlMode.BLOCK -> AccentSosRed.copy(alpha = 0.35f)
                        }
                    )
                ) {
                    Text(
                        text = when (app.mode) {
                            AppControlMode.ALLOW -> "Allowed"
                            AppControlMode.LIMIT -> "${app.limitMinutes}m Limit"
                            AppControlMode.BLOCK -> "Blocked"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = when (app.mode) {
                            AppControlMode.ALLOW -> ForestGreenDeep
                            AppControlMode.LIMIT -> RefGoldInk
                            AppControlMode.BLOCK -> AccentSosRed
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(AppControlMode.ALLOW, "Allow", Icons.Rounded.CheckCircle),
                    Triple(AppControlMode.BLOCK, "Block", Icons.Rounded.Block)
                ).forEach { (mode, label, icon) ->
                    val isSelected = if (mode == AppControlMode.ALLOW) {
                        app.mode != AppControlMode.BLOCK
                    } else {
                        app.mode == AppControlMode.BLOCK
                    }
                    val selectedBg = if (mode == AppControlMode.ALLOW) LimeBright else AccentSosRedSoft
                    val selectedInk = if (mode == AppControlMode.ALLOW) ForestGreenDeep else AccentSosRed
                    val selectedBorder = if (mode == AppControlMode.ALLOW) ForestGreenPrimary.copy(alpha = 0.45f) else AccentSosRed
                    val unselectedInk = InkPrimary

                    Surface(
                        onClick = { onModeChanged(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) selectedBg else PureWhite,
                        border = BorderStroke(
                            width = if (isSelected) 1.2.dp else 1.dp,
                            color = if (isSelected) selectedBorder else ForestGreenBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("app_rule_${app.packageName}_${mode.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) selectedInk else InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) selectedInk else unselectedInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OriginalAppLogoBadge(
    packageName: String,
    appName: String,
    category: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val installedAppBitmap = remember(packageName) {
        loadInstalledAppIconBitmap(context = context, packageName = packageName)
    }
    val fallbackDrawableRes = remember(packageName, category) {
        originalBrandLogoDrawableFor(packageName = packageName, category = category)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PureWhite,
        border = BorderStroke(0.8.dp, ForestGreenBorder.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
        modifier = modifier.size(46.dp)
    ) {
        if (installedAppBitmap != null) {
            Image(
                bitmap = installedAppBitmap,
                contentDescription = "$appName logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Image(
                painter = painterResource(id = fallbackDrawableRes),
                contentDescription = "$appName logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
            )
        }
    }
}

private fun loadInstalledAppIconBitmap(context: Context, packageName: String): ImageBitmap? {
    return runCatching {
        val drawable = context.packageManager.getApplicationIcon(packageName)
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            drawable.bitmap.asImageBitmap()
        } else {
            val sizePx = 128
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        }
    }.getOrNull()
}

@DrawableRes
private fun originalBrandLogoDrawableFor(packageName: String, category: String): Int {
    return when (packageName) {
        "com.google.android.youtube" -> R.drawable.ic_logo_youtube
        "com.google.android.apps.youtube.kids" -> R.drawable.ic_logo_youtube_kids
        "com.instagram.android" -> R.drawable.ic_logo_instagram
        "com.snapchat.android" -> R.drawable.ic_logo_snapchat
        "com.whatsapp", "com.whatsapp.w4b" -> R.drawable.ic_logo_whatsapp
        "com.android.chrome" -> R.drawable.ic_logo_browser
        "com.android.vending" -> R.drawable.ic_logo_playstore
        "com.dts.freefiremax", "com.dts.freefireth" -> R.drawable.ic_logo_freefire
        "com.pubg.imobile" -> R.drawable.ic_logo_bgmi
        "com.roblox.client" -> R.drawable.ic_logo_roblox
        "com.kiloo.subwaysurf" -> R.drawable.ic_logo_subway_surfers
        "com.ludo.king" -> R.drawable.ic_logo_ludo_king
        "com.supercell.clashofclans" -> R.drawable.ic_logo_clash_of_clans
        "com.netflix.mediaclient" -> R.drawable.ic_logo_netflix
        "com.spotify.music" -> R.drawable.ic_logo_spotify
        "com.discord" -> R.drawable.ic_logo_discord
        "com.zhiliaoapp.musically" -> R.drawable.ic_logo_short_video
        "com.duolingo" -> R.drawable.ic_logo_duolingo
        "org.khanacademy.android" -> R.drawable.ic_logo_khan_kids
        else -> when (category.lowercase()) {
            "video", "kids video", "streaming" -> R.drawable.ic_logo_youtube
            "social" -> R.drawable.ic_logo_instagram
            "messaging", "chat" -> R.drawable.ic_logo_whatsapp
            "browser" -> R.drawable.ic_logo_browser
            "store" -> R.drawable.ic_logo_playstore
            "education" -> R.drawable.ic_logo_khan_kids
            else -> R.drawable.ic_logo_games
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebsiteControlDialog(
    policy: ParentalPolicyState,
    onToggleSafeBrowsing: (Boolean) -> Unit,
    onAddBlockedSite: (String) -> Unit,
    onRemoveBlockedSite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newSiteInput by remember { mutableStateOf("") }
    var testUrlInput by remember { mutableStateOf("") }
    var testResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = ForestGreenPrimary)
                Text(
                    text = "Website Control",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = ForestGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ForestGreenBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Safe Browsing Filter",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "Automatically blocks adult, betting & unsafe URLs",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        Switch(
                            checked = policy.safeWebFilterEnabled,
                            onCheckedChange = onToggleSafeBrowsing,
                            colors = SwitchDefaults.colors(checkedTrackColor = ForestGreenPrimary)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSiteInput,
                        onValueChange = { newSiteInput = it },
                        label = { Text("Add Website to Block") },
                        placeholder = { Text("e.g. poki.com") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("block_site_input")
                    )
                    Button(
                        onClick = {
                            val cleanHost = newSiteInput.trim().lowercase()
                                .removePrefix("https://")
                                .removePrefix("http://")
                                .removePrefix("www.")
                                .substringBefore("/")
                            if (cleanHost.isNotBlank()) {
                                onAddBlockedSite(cleanHost)
                                newSiteInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Block website", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Block", fontWeight = FontWeight.ExtraBold)
                    }
                }

                Text(
                    text = "Blocked Websites (${policy.blockedSites.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    policy.blockedSites.forEach { site ->
                        Surface(
                            color = AccentSosRedSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AccentSosRed.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = site,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AccentSosRed
                                )
                                IconButton(onClick = { onRemoveBlockedSite(site) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove $site",
                                        tint = AccentSosRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = ForestGreenBorder.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = testUrlInput,
                        onValueChange = { testUrlInput = it },
                        label = { Text("Check URL Safety") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            testResult = ParentalControlManager.evaluateSiteSafety(testUrlInput, policy)
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Test")
                    }
                }

                testResult?.let { (allowed, message) ->
                    Surface(
                        color = if (allowed) ForestGreenSoft else AccentSosRedSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (allowed) ForestGreenDeep else AccentSosRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite)
            ) {
                Text("Done", fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}

@Composable
fun LiveScreenViewDialog(
    childName: String,
    mirror: ScreenMirrorLiveState,
    decodedMirrorBitmap: ImageBitmap?,
    childConsentStatus: Boolean?, // null = pending prompt, true = Allowed, false = Denied
    onChildAllow: () -> Unit,
    onChildDeny: () -> Unit,
    onRequestAndroidMediaProjection: () -> Unit,
    onStopLiveView: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.ScreenShare, contentDescription = null, tint = ForestGreenPrimary)
                Text(
                    text = "Live Screen View",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (childConsentStatus) {
                    null -> {
                        // Child device awareness & explicit Allow / Deny consent screen
                        Surface(
                            color = ForestGreenDeep,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.5.dp, LimeBright),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = PureWhite.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhonelinkSetup,
                                            contentDescription = null,
                                            tint = LimeBright,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "$childName's Phone Prompt",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = LimeBright
                                )
                                Text(
                                    text = "Parent wants to see your screen",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PureWhite,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Only after $childName taps Allow can the parent view the screen. A visible 'Parent is Watching' badge will stay on $childName's phone.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.86f),
                                    textAlign = TextAlign.Center
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onChildDeny,
                                        border = BorderStroke(1.5.dp, Color(0xFFFCA5A5)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFECACA)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("live_view_deny_button")
                                    ) {
                                        Text("Deny", fontWeight = FontWeight.ExtraBold)
                                    }
                                    Button(
                                        onClick = onChildAllow,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = LimeBright,
                                            contentColor = LimeDeepInk
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("live_view_allow_button")
                                    ) {
                                        Text("Allow", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }

                    false -> {
                        Surface(
                            color = AccentSosRedSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AccentSosRed.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.StopScreenShare, contentDescription = null, tint = AccentSosRed, modifier = Modifier.size(34.dp))
                                Text(
                                    text = "Live Screen View Denied by $childName",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AccentSosRed,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Parent cannot view child screen without child's Allow approval and Android MediaProjection consent.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    true -> {
                        // Approved! Show "Parent is Watching" badge + live stream/Android MediaProjection trigger
                        Surface(
                            color = ForestGreenDeep,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, LimeBright),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = "Parent is Watching",
                                    tint = LimeBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Parent is Watching • Shown on $childName's Phone",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PureWhite
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ForestGreenDeep, ForestGreenMid)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (decodedMirrorBitmap != null) {
                                Image(
                                    bitmap = decodedMirrorBitmap,
                                    contentDescription = "Live child screen stream",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            } else {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cast,
                                        contentDescription = null,
                                        tint = LimeBright,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Text(
                                        text = "$childName Approved Live View",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Active App: ${mirror.activeAppLabel} • Safe Mode ON",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LimeBright
                                    )
                                    Button(
                                        onClick = onRequestAndroidMediaProjection,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = LimeBright,
                                            contentColor = LimeDeepInk
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Start System Screen Cast", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onStopLiveView,
                            border = BorderStroke(1.2.dp, AccentSosRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentSosRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.StopScreenShare, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop Live View", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", fontWeight = FontWeight.Bold, color = ForestGreenPrimary)
            }
        }
    )
}

@Composable
fun MessageSafetyAlertDialog(
    alerts: List<MessageSafetyAlertToggle>,
    onToggleAlertKind: (MessageSafetyAlertKind, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null, tint = ForestGreenPrimary)
                Text(
                    text = "WhatsApp Chats & SMS Check",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Explicit End-to-End Encryption & Privacy Card
                Surface(
                    color = ForestGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ForestGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = ForestGreenDeep)
                        Column {
                            Text(
                                text = "WhatsApp is End-to-End Encrypted",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "Walk & Suraksha does NOT read or show full WhatsApp chat text or full SMS text. Only safety flag alerts below are monitored with child awareness.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }

                // ONLY 3 Safety Alert Categories (Zero raw message text)
                alerts.forEach { item ->
                    val icon = when (item.kind) {
                        MessageSafetyAlertKind.UNKNOWN_NUMBER -> Icons.Rounded.SmsFailed
                        MessageSafetyAlertKind.SCAM_LINK -> Icons.Rounded.LinkOff
                        MessageSafetyAlertKind.BAD_WORDS -> Icons.Rounded.ReportProblem
                    }
                    Surface(
                        color = PureWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ForestGreenBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = LimeSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(icon, contentDescription = null, tint = ForestGreenDeep, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column {
                                    Text(
                                        text = item.kind.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ForestGreenDeep
                                    )
                                    Text(
                                        text = item.kind.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                    Text(
                                        text = "Today: ${item.alertsToday} alerts",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldProgress
                                    )
                                }
                            }
                            Switch(
                                checked = item.isEnabled,
                                onCheckedChange = { enabled -> onToggleAlertKind(item.kind, enabled) },
                                colors = SwitchDefaults.colors(checkedTrackColor = ForestGreenPrimary)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite)
            ) {
                Text("Done", fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}

@Composable
fun CallScammerBlockDialog(
    blockedNumbers: List<BlockedNumberRule>,
    totalBlockedCount: Int,
    scammerProtectionOn: Boolean,
    hasCallScreeningRole: Boolean,
    onToggleScammerProtection: (Boolean) -> Unit,
    onRequestCallScreeningRole: () -> Unit,
    onAddBlockedNumber: (number: String, label: String) -> Unit,
    onRemoveBlockedNumber: (id: String) -> Unit,
    onDismiss: () -> Unit
) {
    var numberInput by remember { mutableStateOf("") }
    var labelInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.PhoneDisabled, contentDescription = null, tint = ForestGreenPrimary)
                Text(
                    text = "Phone Number Blocks & Scammer Block",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = ForestGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ForestGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Scammer Protection",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "$totalBlockedCount Blocked • Uses Android CallScreeningService",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        Switch(
                            checked = scammerProtectionOn,
                            onCheckedChange = onToggleScammerProtection,
                            colors = SwitchDefaults.colors(checkedTrackColor = ForestGreenPrimary)
                        )
                    }
                }

                if (!hasCallScreeningRole) {
                    OutlinedButton(
                        onClick = onRequestCallScreeningRole,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ForestGreenPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.GppGood, contentDescription = null, tint = ForestGreenPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Enable Android CallScreeningService", color = ForestGreenDeep, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = numberInput,
                    onValueChange = { raw -> numberInput = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(14) },
                    label = { Text("Add Number to Block") },
                    placeholder = { Text("+91 98765 43210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("block_number_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = labelInput,
                        onValueChange = { labelInput = it.take(28) },
                        label = { Text("Label (Optional)") },
                        placeholder = { Text("Spam / Unknown") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val digits = KidsCallScreeningService.normalizePhoneDigits(numberInput)
                            if (digits.length >= 6) {
                                onAddBlockedNumber(
                                    numberInput.trim(),
                                    labelInput.trim().ifBlank { "Parent Blocked Number" }
                                )
                                numberInput = ""
                                labelInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Block", fontWeight = FontWeight.ExtraBold)
                    }
                }

                Text(
                    text = "Blocked Numbers (${blockedNumbers.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )

                blockedNumbers.forEach { entry ->
                    Surface(
                        color = SurfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.number,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ForestGreenDeep
                                )
                                Text(
                                    text = "${entry.label} • ${entry.reason}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            IconButton(onClick = { onRemoveBlockedNumber(entry.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Unblock ${entry.number}",
                                    tint = AccentSosRed
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite)
            ) {
                Text("Done", fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}

@Composable
fun AddSafeZoneDialog(
    onAddSafeZone: (name: String, address: String, radiusMeters: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var radius by remember { mutableIntStateOf(250) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreenPrimary)
                Text("Add Safe Zone", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = ForestGreenDeep)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24) },
                    label = { Text("Zone Name (e.g. Tuition / Park)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it.take(60) },
                    label = { Text("Address / Landmark") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Safe Radius",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(150, 250, 500).forEach { r ->
                        FilterChip(
                            selected = radius == r,
                            onClick = { radius = r },
                            label = { Text("${r}m") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && address.isNotBlank()) {
                        onAddSafeZone(name.trim(), address.trim(), radius)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite)
            ) {
                Text("Save Zone", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ForestGreenPrimary)
            }
        }
    )
}

@Composable
fun KidsGuardSettingsDialog(
    policy: ParentalPolicyState,
    hasNotificationPermission: Boolean,
    hasUsagePermission: Boolean,
    hasCallScreeningRole: Boolean,
    onToggleGuard: (Boolean) -> Unit,
    onToggleBedtimeLock: (Boolean) -> Unit,
    onEnablePersistentNotification: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRequestCallScreening: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = ForestGreenPrimary)
                Text(
                    text = "Kids Guard & Official APIs",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = ForestGreenSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ForestGreenBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kids Guard Protection", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreenDeep)
                            Text("Parent consent & child awareness ON", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Switch(
                            checked = policy.guardEnabled,
                            onCheckedChange = onToggleGuard,
                            colors = SwitchDefaults.colors(checkedTrackColor = ForestGreenPrimary)
                        )
                    }
                }

                Surface(
                    color = SurfaceMuted,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Study / Bedtime Lock", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreenDeep)
                            Text("Pause entertainment & games instantly", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                        Switch(
                            checked = policy.bedtimeLockEnabled,
                            onCheckedChange = onToggleBedtimeLock,
                            colors = SwitchDefaults.colors(checkedTrackColor = ForestGreenPrimary)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEnablePersistentNotification,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ForestGreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasNotificationPermission) {
                            "Refresh 'Kids Guard Protection is ON' Notification"
                        } else {
                            "Enable Persistent Child Notification"
                        },
                        color = ForestGreenDeep,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenUsageAccess,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Devices, contentDescription = null, tint = ForestGreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasUsagePermission) "UsageStatsManager Granted" else "Grant Android UsageStats Access",
                        color = ForestGreenDeep,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onRequestCallScreening,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.PhoneDisabled, contentDescription = null, tint = ForestGreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasCallScreeningRole) "CallScreeningService Active" else "Enable Android CallScreening Role",
                        color = ForestGreenDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BtnSafetySolid, contentColor = PureWhite)
            ) {
                Text("Done", fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}

private fun generateQrImageBitmap(content: String, sizePx: Int): ImageBitmap? {
    return runCatching {
        val bitMatrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val darkGreenArgb = android.graphics.Color.rgb(10, 61, 42)
        val whiteArgb = android.graphics.Color.WHITE
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) darkGreenArgb else whiteArgb)
            }
        }
        bitmap.asImageBitmap()
    }.getOrNull()
}
