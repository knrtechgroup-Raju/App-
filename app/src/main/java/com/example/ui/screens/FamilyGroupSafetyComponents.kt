package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.FamilySafeZone
import com.example.data.FamilyZoneAlert
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.LimeDeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkTheme

internal data class AdultFamilyMemberItem(
    val id: String,
    val name: String,
    val shortName: String,
    val isYou: Boolean,
    val phone: String,
    val statusText: String,
    val batteryPercent: Int,
    val stepsFormatted: String,
    val locationLabel: String,
    val zoneName: String,
    val isInSafeZone: Boolean,
    val locationSharingOn: Boolean,
    val avatarRes: Int,
    val mapXFraction: Float,
    val mapYFraction: Float,
    val latitude: Double,
    val longitude: Double
) {
    val mapLink: String
        get() = "https://maps.google.com/?q=$latitude,$longitude"
}

internal fun defaultAdultFamilyRoster(): List<AdultFamilyMemberItem> = listOf(
    AdultFamilyMemberItem(
        id = "member_ramesh",
        name = "Ramesh Kumar",
        shortName = "Ramesh",
        isYou = true,
        phone = "9848011223",
        statusText = "At Home • Safe Zone",
        batteryPercent = 98,
        stepsFormatted = "4,200 Steps",
        locationLabel = "At Home",
        zoneName = "Home",
        isInSafeZone = true,
        locationSharingOn = true,
        avatarRes = R.drawable.img_ramesh_avatar_1797412449484,
        mapXFraction = 0.14f,
        mapYFraction = 0.36f,
        latitude = 17.4418,
        longitude = 78.3472
    ),
    AdultFamilyMemberItem(
        id = "member_priya",
        name = "Priya Sharma",
        shortName = "Priya",
        isYou = false,
        phone = "9848022334",
        statusText = "At Green Park • Safe Zone",
        batteryPercent = 86,
        stepsFormatted = "3,150 Steps",
        locationLabel = "At Green Park",
        zoneName = "Green Park",
        isInSafeZone = true,
        locationSharingOn = true,
        avatarRes = R.drawable.img_priya_avatar_1797412124877,
        mapXFraction = 0.56f,
        mapYFraction = 0.23f,
        latitude = 17.4379,
        longitude = 78.3536
    ),
    AdultFamilyMemberItem(
        id = "member_aarav",
        name = "Aarav Kumar",
        shortName = "Aarav",
        isYou = false,
        phone = "9848033445",
        statusText = "At Office • 1.2 km away",
        batteryPercent = 72,
        stepsFormatted = "2,480 Steps",
        locationLabel = "At Office",
        zoneName = "Office / School",
        isInSafeZone = true,
        locationSharingOn = true,
        avatarRes = R.drawable.img_aarav_adult_avatar_1797412450196,
        mapXFraction = 0.43f,
        mapYFraction = 0.52f,
        latitude = 17.4452,
        longitude = 78.3526
    ),
    AdultFamilyMemberItem(
        id = "member_ananya",
        name = "Ananya Kumar",
        shortName = "Ananya",
        isYou = false,
        phone = "9848044556",
        statusText = "Walking • 800 m away",
        batteryPercent = 64,
        stepsFormatted = "5,610 Steps",
        locationLabel = "At Green Park",
        zoneName = "Green Park",
        isInSafeZone = true,
        locationSharingOn = true,
        avatarRes = R.drawable.img_ananya_avatar_1797412450797,
        mapXFraction = 0.62f,
        mapYFraction = 0.68f,
        latitude = 17.4371,
        longitude = 78.3541
    )
)

@Composable
internal fun FamilyLiveGroupMapCard(
    members: List<AdultFamilyMemberItem>,
    safeZones: List<FamilySafeZone>,
    lastSyncedLabel: String,
    onRefreshClick: () -> Unit,
    onFullScreenClick: () -> Unit,
    onMemberPinClick: (AdultFamilyMemberItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val sharingCount = members.count { it.locationSharingOn }
    val homeZoneActive = safeZones.firstOrNull { it.zoneType == "HOME" }?.active ?: true
    val parkZoneActive = safeZones.firstOrNull { it.zoneType == "PARK" }?.active ?: true

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("family_live_group_map_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Interactive Map Area with Top Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(238.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(Color(0xFFF3F6F1))
            ) {
                FamilyStylizedMapCanvas(
                    homeZoneActive = homeZoneActive,
                    parkZoneActive = parkZoneActive,
                    modifier = Modifier.fillMaxSize()
                )

                // Home Safe Zone Label
                if (homeZoneActive) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 86.dp, top = 74.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(PureWhite)
                                .border(1.dp, Color(0xFF4ADE80), RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "Home Safe Zone",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ForestGreenDeep
                        )
                    }
                }

                // Green Park Safe Zone Label
                if (parkZoneActive) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 36.dp, bottom = 36.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Park,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "Green Park\nSafe Zone",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ForestGreenDeep
                        )
                    }
                }

                // 4 Consented Adult Member Photo Pins on Map
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val mapW = maxWidth
                    val mapH = maxHeight
                    members.filter { it.locationSharingOn }.forEach { member ->
                        val px = (mapW * member.mapXFraction).coerceIn(8.dp, mapW - 64.dp)
                        val py = (mapH * member.mapYFraction).coerceIn(48.dp, mapH - 64.dp)
                        MapMemberAvatarPin(
                            member = member,
                            onClick = { onMemberPinClick(member) },
                            modifier = Modifier.offset(x = px, y = py)
                        )
                    }
                }

                // Top Header Bar inside Map Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite.copy(alpha = 0.94f),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                )
                                Text(
                                    text = "Live Group Map",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = InkMuted,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Hyderabad • Koramangala",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onRefreshClick)
                                .testTag("family_map_refresh_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhite.copy(alpha = 0.95f),
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, Color(0xFFDDE7E0))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh live locations",
                                        tint = ForestGreenPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Refresh",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ForestGreenDeep
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onFullScreenClick)
                                .testTag("family_map_fullscreen_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhite.copy(alpha = 0.95f),
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, Color(0xFFDDE7E0)),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fullscreen,
                                        contentDescription = "Full Screen Map",
                                        tint = ForestGreenDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // North Compass Pill on bottom-right
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite.copy(alpha = 0.92f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "N",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // Map Bottom Summary Strip: 4/4 Safe Members | Within Safe Zones | Updated Just Now
            HorizontalDivider(color = Color(0xFFE9F0EB), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MapFooterMetric(
                    icon = Icons.Rounded.VerifiedUser,
                    text = "$sharingCount/${members.size} Safe Members"
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(Color(0xFFD9E4DD))
                )
                MapFooterMetric(
                    icon = Icons.Rounded.LocationOn,
                    text = "Within Safe Zones"
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(Color(0xFFD9E4DD))
                )
                MapFooterMetric(
                    icon = Icons.Rounded.Schedule,
                    text = "Updated $lastSyncedLabel"
                )
            }
        }
    }
}

@Composable
private fun FamilyStylizedMapCanvas(
    homeZoneActive: Boolean,
    parkZoneActive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Park patches & river channel
        drawOval(
            color = Color(0xFFD8EED5),
            topLeft = Offset(w * 0.62f, h * 0.44f),
            size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.52f)
        )
        drawOval(
            color = Color(0xFFDFF2DC),
            topLeft = Offset(w * 0.06f, h * 0.14f),
            size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.52f)
        )

        // Subtle street grid lines
        val roadColor = PureWhite
        drawLine(roadColor, Offset(0f, h * 0.25f), Offset(w, h * 0.72f), strokeWidth = 10f)
        drawLine(roadColor, Offset(w * 0.18f, h), Offset(w * 0.84f, 0f), strokeWidth = 12f)
        drawLine(roadColor, Offset(0f, h * 0.68f), Offset(w * 0.68f, h * 0.12f), strokeWidth = 8f)
        drawLine(Color(0xFFBAE6FD), Offset(w * 0.64f, 0f), Offset(w * 0.92f, h * 0.34f), strokeWidth = 16f)

        // Home Safe Zone Green Circle
        if (homeZoneActive) {
            val homeCenter = Offset(w * 0.28f, h * 0.44f)
            val homeRadius = w * 0.21f
            drawCircle(
                color = Color(0xFF22C55E).copy(alpha = 0.16f),
                radius = homeRadius,
                center = homeCenter
            )
            drawCircle(
                color = Color(0xFF16A34A).copy(alpha = 0.55f),
                radius = homeRadius,
                center = homeCenter,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }

        // Green Park Safe Zone Green Circle
        if (parkZoneActive) {
            val parkCenter = Offset(w * 0.78f, h * 0.68f)
            val parkRadius = w * 0.19f
            drawCircle(
                color = Color(0xFF22C55E).copy(alpha = 0.18f),
                radius = parkRadius,
                center = parkCenter
            )
            drawCircle(
                color = Color(0xFF16A34A).copy(alpha = 0.55f),
                radius = parkRadius,
                center = parkCenter,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }

        // Blue dotted live route line connecting members & zones
        val routePath = Path().apply {
            moveTo(w * 0.24f, h * 0.84f)
            lineTo(w * 0.47f, h * 0.56f)
            lineTo(w * 0.64f, h * 0.36f)
            lineTo(w * 0.78f, h * 0.44f)
        }
        drawPath(
            path = routePath,
            color = Color(0xFF2563EB),
            style = Stroke(
                width = 3.2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        )

        // Glowing blue origin pulse dot on route
        drawCircle(
            color = Color(0xFF3B82F6).copy(alpha = 0.25f),
            radius = 16.dp.toPx(),
            center = Offset(w * 0.25f, h * 0.82f)
        )
        drawCircle(
            color = PureWhite,
            radius = 8.dp.toPx(),
            center = Offset(w * 0.25f, h * 0.82f)
        )
        drawCircle(
            color = Color(0xFF2563EB),
            radius = 5.5.dp.toPx(),
            center = Offset(w * 0.25f, h * 0.82f)
        )
    }
}

@Composable
private fun MapMemberAvatarPin(
    member: AdultFamilyMemberItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("map_pin_${member.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Image(
                painter = painterResource(id = member.avatarRes),
                contentDescription = "${member.shortName} map pin",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (member.isInSafeZone) Color(0xFF16A34A) else Color(0xFF2563EB),
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(PureWhite)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFF22C55E))
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = PureWhite.copy(alpha = 0.95f),
            shadowElevation = 2.dp
        ) {
            Text(
                text = member.shortName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ForestGreenDeep,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun MapFooterMetric(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ForestGreenPrimary,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = InkPrimary,
            maxLines = 1
        )
    }
}

@Composable
internal fun AdultFamilyMemberRowCard(
    member: AdultFamilyMemberItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val batteryColor = when {
        member.batteryPercent >= 80 -> Color(0xFF16A34A)
        member.batteryPercent >= 65 -> Color(0xFF22C55E)
        else -> Color(0xFFF59E0B)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("family_member_row_${member.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = member.avatarRes),
                contentDescription = "${member.name} portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = if (member.locationSharingOn) Color(0xFF22C55E) else InkMuted,
                        shape = CircleShape
                    )
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (member.isYou) "${member.name} (You)" else member.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = ForestGreenDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (member.isYou) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFDCFCE7)
                        ) {
                            Text(
                                text = "You",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFF15803D),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = when {
                            member.statusText.contains("Home") -> Icons.Rounded.Home
                            member.statusText.contains("Park") -> Icons.Rounded.Park
                            member.statusText.contains("Office") -> Icons.Rounded.Work
                            else -> Icons.AutoMirrored.Rounded.DirectionsWalk
                        },
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (member.locationSharingOn) member.statusText else "Location Sharing OFF (Paused)",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Required Consent Badge: "Location Sharing ON"
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (member.locationSharingOn) Color(0xFFEAF7ED) else Color(0xFFF3F4F6)
                ) {
                    Text(
                        text = if (member.locationSharingOn) "Location Sharing ON" else "Location Sharing OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (member.locationSharingOn) Color(0xFF15803D) else InkMuted,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${member.batteryPercent}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = InkPrimary
                    )
                    Icon(
                        imageVector = if (member.batteryPercent >= 90) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                        contentDescription = "Battery ${member.batteryPercent}%",
                        tint = batteryColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = member.stepsFormatted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = InkSecondary
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open member details",
                tint = InkMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun FamilySafeZonesRowSection(
    safeZones: List<FamilySafeZone>,
    isSignedIn: Boolean,
    onManageClick: () -> Unit,
    onZoneClick: (FamilySafeZone) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Safe Zones",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                if (isSignedIn) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LimeAccent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = LimeAccent,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Firebase",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = LimeAccent
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onManageClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("family_manage_safe_zones"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Manage",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = LimeAccent
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            safeZones.take(3).forEach { zone ->
                val (icon, boxBg) = when (zone.zoneType) {
                    "HOME" -> Icons.Rounded.Home to LimeBright
                    "OFFICE" -> Icons.Rounded.School to Color(0xFF0284C7)
                    else -> Icons.Rounded.Park to Color(0xFF16A34A)
                }
                Surface(
                    onClick = { onZoneClick(zone) },
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("safe_zone_card_${zone.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(boxBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = zone.name,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ForestGreenDeep,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${zone.radiusMeters} m radius",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = InkSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (zone.active) Color(0xFF16A34A) else InkMuted)
                                )
                                Text(
                                    text = if (zone.active) "Active" else "Paused",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (zone.active) ForestGreenDeep else InkMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = if (zone.active) "Active" else "Inactive",
                                tint = if (zone.active) Color(0xFF16A34A) else InkMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FamilyBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onFamilyClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val walkPalette = WalkTheme.colors
    Surface(
        color = walkPalette.navBarSurface,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, walkPalette.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FamilyNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = false,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_home_button")
            )
            FamilyNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_activity_button")
            )
            FamilyNavTab(
                icon = Icons.Rounded.Groups,
                label = "Family",
                selected = true,
                onClick = onFamilyClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_family_button")
            )
            FamilyNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_rewards_button")
            )
            FamilyNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = false,
                onClick = onProfileClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("footer_profile_button")
            )
        }
    }
}

@Composable
private fun FamilyNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkPalette = WalkTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFFDFF7C6) else Color.Transparent,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ForestGreenPrimary else walkPalette.inkSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) ForestGreenDeep else walkPalette.inkSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun MemberDetailSafetyDialog(
    member: AdultFamilyMemberItem,
    onToggleLocationSharing: (Boolean) -> Unit,
    onOpenLiveLocation: () -> Unit,
    onCallMember: () -> Unit,
    onMessageMember: () -> Unit,
    onSosTrigger: () -> Unit,
    onSimulateZoneEvent: (zoneName: String, eventType: String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = member.avatarRes),
                            contentDescription = member.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color(0xFF16A34A), CircleShape)
                        )
                        Column {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "${member.statusText} • ${member.batteryPercent}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ForestGreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ForestGreenDeep)
                        }
                    }
                }

                // Consent Location Sharing ON/OFF Toggle
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ForestGreenSoft,
                    border = BorderStroke(1.dp, Color(0xFFC5E5CF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (member.locationSharingOn) "Location Sharing ON" else "Location Sharing OFF",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "Adult member consent • Can turn ON/OFF anytime",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        Switch(
                            checked = member.locationSharingOn,
                            onCheckedChange = onToggleLocationSharing,
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF16A34A)),
                            modifier = Modifier.testTag("member_location_consent_switch")
                        )
                    }
                }

                // 4 Primary Member Actions: Live Location, Call, Message, SOS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MemberActionButton(
                        icon = Icons.Rounded.MyLocation,
                        label = "Live Map",
                        container = ForestGreenDeep,
                        content = PureWhite,
                        onClick = onOpenLiveLocation,
                        modifier = Modifier.weight(1f)
                    )
                    MemberActionButton(
                        icon = Icons.Rounded.Call,
                        label = "Call",
                        container = Color(0xFF16A34A),
                        content = PureWhite,
                        onClick = onCallMember,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MemberActionButton(
                        icon = Icons.AutoMirrored.Rounded.Message,
                        label = "Message",
                        container = Color(0xFF0284C7),
                        content = PureWhite,
                        onClick = onMessageMember,
                        modifier = Modifier.weight(1f)
                    )
                    MemberActionButton(
                        icon = Icons.Rounded.Warning,
                        label = "SOS Alert",
                        container = Color(0xFFDC2626),
                        content = PureWhite,
                        onClick = onSosTrigger,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Safe Zone Entry / Exit Alert trigger
                HorizontalDivider(color = Color(0xFFE9F0EB))
                Text(
                    text = "Safe Zone Boundary Alerts (${member.zoneName})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSimulateZoneEvent(member.zoneName, "ENTERED") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, Color(0xFF16A34A))
                    ) {
                        Text("Arrived Alert", fontSize = 12.sp, color = Color(0xFF15803D))
                    }
                    OutlinedButton(
                        onClick = { onSimulateZoneEvent(member.zoneName, "LEFT") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, Color(0xFFD97706))
                    ) {
                        Text("Left Zone Alert", fontSize = 12.sp, color = Color(0xFFB45309))
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberActionButton(
    icon: ImageVector,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        modifier = modifier.height(48.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
internal fun ManageSafeZonesDialog(
    zones: List<FamilySafeZone>,
    zoneAlerts: List<FamilyZoneAlert>,
    onSaveZones: (List<FamilySafeZone>) -> Unit,
    onSendTestAlert: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var draftZones by remember(zones) { mutableStateOf(zones) }
    var newZoneName by remember { mutableStateOf("") }
    var newZoneRadius by remember { mutableIntStateOf(400) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Manage Safe Zones (Firebase)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )

                draftZones.forEachIndexed { idx, z ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ForestGreenSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = z.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ForestGreenDeep
                                    )
                                    Text(
                                        text = "${z.radiusMeters} m radius • ${if (z.active) "Active" else "Paused"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                                Switch(
                                    checked = z.active,
                                    onCheckedChange = { checked ->
                                        draftZones = draftZones.mapIndexed { i, item ->
                                            if (i == idx) item.copy(active = checked) else item
                                        }
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF16A34A))
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(300, 400, 500, 800).forEach { r ->
                                    FilterChip(
                                        selected = z.radiusMeters == r,
                                        onClick = {
                                            draftZones = draftZones.mapIndexed { i, item ->
                                                if (i == idx) item.copy(radiusMeters = r) else item
                                            }
                                        },
                                        label = { Text("${r}m", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ForestGreenDeep,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Add New Safe Zone
                OutlinedTextField(
                    value = newZoneName,
                    onValueChange = { newZoneName = it.take(30) },
                    label = { Text("Add Safe Zone (Ex: Gym, Temple)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (newZoneName.trim().length >= 2) {
                                draftZones = draftZones + FamilySafeZone(
                                    id = "zone_${System.currentTimeMillis()}",
                                    name = newZoneName.trim(),
                                    radiusMeters = newZoneRadius,
                                    active = true,
                                    zoneType = "PARK"
                                )
                                newZoneName = ""
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Zone")
                    }
                    Button(
                        onClick = {
                            onSendTestAlert(draftZones.firstOrNull()?.name ?: "Home", "ENTERED")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = PureWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Zone Alert")
                    }
                }

                if (zoneAlerts.isNotEmpty()) {
                    Text(
                        text = "Recent Zone Alerts:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreenDeep
                    )
                    zoneAlerts.take(3).forEach { a ->
                        Text(
                            text = "• ${a.memberName} ${if (a.eventType == "LEFT") "left" else "entered"} ${a.zoneName} (${a.timeLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = { onSaveZones(draftZones) },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite),
                        modifier = Modifier.testTag("save_safe_zones_firebase_button")
                    ) {
                        Text("Save to Firebase")
                    }
                }
            }
        }
    }
}
