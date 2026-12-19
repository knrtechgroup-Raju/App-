package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TvOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppRemoteControlConfig
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import com.example.ui.theme.SurakshaGreenBorder
import com.example.ui.theme.SurakshaGreenDark
import com.example.ui.theme.SurakshaGreenSoft

@Composable
internal fun AdminWebControlTabContent(
    currentConfig: AppRemoteControlConfig,
    isAdminUser: Boolean,
    isSignedIn: Boolean,
    onSaveConfig: (AppRemoteControlConfig) -> Unit
) {
    val dbId = stringResource(R.string.firestore_database_id)

    var maintenanceMode by remember(currentConfig) { mutableStateOf(currentConfig.maintenanceMode) }
    var adsEnabled by remember(currentConfig) { mutableStateOf(currentConfig.adsEnabled) }
    var sosEnabled by remember(currentConfig) { mutableStateOf(currentConfig.sosEnabled) }
    var voiceSosEnabled by remember(currentConfig) { mutableStateOf(currentConfig.voiceSosEnabled) }
    var coinMultiplier by remember(currentConfig) { mutableIntStateOf(currentConfig.coinMultiplier.coerceIn(1, 5)) }
    var showAnnouncement by remember(currentConfig) { mutableStateOf(currentConfig.showAnnouncementBanner) }
    var announcementTitle by remember(currentConfig) { mutableStateOf(currentConfig.announcementTitle) }
    var announcementBody by remember(currentConfig) { mutableStateOf(currentConfig.announcementBody) }
    var forceUpdate by remember(currentConfig) { mutableStateOf(currentConfig.forceUpdate) }
    var minAppVersion by remember(currentConfig) { mutableStateOf(currentConfig.minAppVersion.ifBlank { "1.0.0" }) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live Web Panel Bridge Status Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, if (isAdminUser) SurakshaGreen else SurakshaGreenBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isSignedIn) SurakshaGreenSoft else Color(0xFFFFF7ED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = if (isSignedIn) SurakshaGreenDark else Color(0xFFEA580C),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Web Panel Live Sync",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "Firestore: app_remote_control/global",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isAdminUser) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                    ) {
                        Text(
                            text = if (isAdminUser) "ADMIN LIVE" else "READ ONLY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = if (isAdminUser) Color(0xFF166534) else Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "Database ID: $dbId\nChanges made from the Web Admin Panel (web-admin-panel/index.html) or here take effect immediately on all connected WalkSuraksha apps.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                    color = InkSecondary
                )

                if (!isAdminUser) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFCD34D))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                            Text(
                                text = "Sign in with Admin Google account (knrtechgroup@gmail.com) to edit and push remote controls.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                }
            }
        }

        // Core App Switches Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SurakshaGreenBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Live App Controls",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )

                RemoteToggleRow(
                    icon = Icons.Rounded.Construction,
                    iconTint = Color(0xFFDC2626),
                    title = "Maintenance Mode",
                    subtitle = "Pause app for users while updating",
                    checked = maintenanceMode,
                    enabled = isAdminUser,
                    onCheckedChange = { maintenanceMode = it },
                    testTag = "web_control_maintenance_switch"
                )
                HorizontalDivider(color = Color(0xFFEDF2EE))

                RemoteToggleRow(
                    icon = Icons.Rounded.TvOff,
                    iconTint = Color(0xFF7C3AED),
                    title = "Ads Enabled",
                    subtitle = "Remotely show/hide ads across free users",
                    checked = adsEnabled,
                    enabled = isAdminUser,
                    onCheckedChange = { adsEnabled = it },
                    testTag = "web_control_ads_switch"
                )
                HorizontalDivider(color = Color(0xFFEDF2EE))

                RemoteToggleRow(
                    icon = Icons.Rounded.Shield,
                    iconTint = Color(0xFF15803D),
                    title = "SOS Emergency Button",
                    subtitle = "Master switch for Emergency SOS dispatch",
                    checked = sosEnabled,
                    enabled = isAdminUser,
                    onCheckedChange = { sosEnabled = it },
                    testTag = "web_control_sos_switch"
                )
                HorizontalDivider(color = Color(0xFFEDF2EE))

                RemoteToggleRow(
                    icon = Icons.Rounded.Mic,
                    iconTint = Color(0xFFEA580C),
                    title = "Voice SOS Guard",
                    subtitle = "Hands-free Telugu/English/Hindi voice trigger",
                    checked = voiceSosEnabled,
                    enabled = isAdminUser,
                    onCheckedChange = { voiceSosEnabled = it },
                    testTag = "web_control_voice_sos_switch"
                )
                HorizontalDivider(color = Color(0xFFEDF2EE))

                // Coin Multiplier Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Coin Multiplier (${coinMultiplier}X)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = "Boost walking rewards remotely",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..5).forEach { mult ->
                        FilterChip(
                            selected = coinMultiplier == mult,
                            onClick = { if (isAdminUser) coinMultiplier = mult },
                            enabled = isAdminUser,
                            label = { Text("${mult}X", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LimeAccent,
                                selectedLabelColor = ForestGreenDeep
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Announcement Banner & Force Update Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SurakshaGreenBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RemoteToggleRow(
                    icon = Icons.Rounded.Campaign,
                    iconTint = Color(0xFFD97706),
                    title = "Home Announcement Banner",
                    subtitle = "Push live notice to every user's Home screen",
                    checked = showAnnouncement,
                    enabled = isAdminUser,
                    onCheckedChange = { showAnnouncement = it },
                    testTag = "web_control_announcement_switch"
                )
                OutlinedTextField(
                    value = announcementTitle,
                    onValueChange = { announcementTitle = it.take(120) },
                    label = { Text("Banner Title") },
                    enabled = isAdminUser,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = announcementBody,
                    onValueChange = { announcementBody = it.take(500) },
                    label = { Text("Banner Message") },
                    enabled = isAdminUser,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = Color(0xFFEDF2EE))

                RemoteToggleRow(
                    icon = Icons.Rounded.SystemUpdate,
                    iconTint = Color(0xFF0284C7),
                    title = "Force App Update",
                    subtitle = "Prompt users below minimum version",
                    checked = forceUpdate,
                    enabled = isAdminUser,
                    onCheckedChange = { forceUpdate = it },
                    testTag = "web_control_force_update_switch"
                )
                OutlinedTextField(
                    value = minAppVersion,
                    onValueChange = { minAppVersion = it.take(20) },
                    label = { Text("Minimum App Version (e.g. 1.0.0)") },
                    enabled = isAdminUser,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onSaveConfig(
                            currentConfig.copy(
                                maintenanceMode = maintenanceMode,
                                adsEnabled = adsEnabled,
                                sosEnabled = sosEnabled,
                                voiceSosEnabled = voiceSosEnabled,
                                coinMultiplier = coinMultiplier,
                                showAnnouncementBanner = showAnnouncement,
                                announcementTitle = announcementTitle.trim(),
                                announcementBody = announcementBody.trim(),
                                forceUpdate = forceUpdate,
                                minAppVersion = minAppVersion.trim().ifBlank { "1.0.0" }
                            )
                        )
                    },
                    enabled = isAdminUser,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreenDeep,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("web_control_push_button")
                ) {
                    Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Push Live to All Apps", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun RemoteToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = SurakshaGreen
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
