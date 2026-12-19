package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.EmergencyContact
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.ForestGreenSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WalkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun EmergencySosHeroCard(
    locationSharingOn: Boolean,
    onToggleLocationSharing: (Boolean) -> Unit,
    onSosHold3SecondsComplete: () -> Unit,
    onShortTapHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "sosRingPulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LimeAccent.copy(alpha = 0.36f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF155D41), Color(0xFF0E4731), Color(0xFF093625))
                )
            )
            .testTag("emergency_sos_hero_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Need Help?",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = "Press and hold SOS",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = LimeAccent
                    )
                    Text(
                        text = "Alert will be sent to your emergency contacts with your live location.",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = PureWhite.copy(alpha = 0.86f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Big Red SOS Hold Button with concentric glowing rings + 3s sweep
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .pointerInput(locationSharingOn) {
                            detectTapGestures(
                                onPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isHolding = true
                                    holdProgress = 0f
                                    var completed = false
                                    val holdJob = scope.launch {
                                        val steps = 30
                                        for (i in 1..steps) {
                                            delay(100L)
                                            holdProgress = i / steps.toFloat()
                                        }
                                        completed = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onSosHold3SecondsComplete()
                                    }
                                    tryAwaitRelease()
                                    isHolding = false
                                    if (!completed) {
                                        holdJob.cancel()
                                        holdProgress = 0f
                                        onShortTapHint()
                                    } else {
                                        holdProgress = 0f
                                    }
                                }
                            )
                        }
                        .testTag("emergency_sos_hold_button"),
                    contentAlignment = Alignment.Center
                ) {
                    // Glowing concentric outer rings
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = this.center
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x66EF4444), Color.Transparent),
                                center = center,
                                radius = size.minDimension * 0.50f * ringScale
                            ),
                            radius = size.minDimension * 0.50f * ringScale,
                            center = center
                        )
                        drawCircle(
                            color = Color(0x38FCA5A5),
                            radius = size.minDimension * 0.48f,
                            center = center,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0x5CFCA5A5),
                            radius = size.minDimension * 0.43f,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0x99F87171),
                            radius = size.minDimension * 0.385f,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        if (isHolding && holdProgress > 0f) {
                            drawArc(
                                color = LimeAccent,
                                startAngle = -90f,
                                sweepAngle = holdProgress * 360f,
                                useCenter = false,
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Inner Red Sphere
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = if (isHolding) {
                                        listOf(Color(0xFFDC2626), Color(0xFF991B1B))
                                    } else {
                                        listOf(Color(0xFFFF4D4D), Color(0xFFD32F2F), Color(0xFFB71C1C))
                                    }
                                )
                            )
                            .border(2.dp, Color(0xFFFCA5A5), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "SOS Hold 3 Seconds",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "SOS",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = PureWhite
                            )
                            Text(
                                text = if (isHolding) {
                                    val secsLeft = ((1f - holdProgress) * 3f).toInt().coerceAtLeast(1)
                                    "HOLD ${secsLeft}s"
                                } else {
                                    "HOLD"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PureWhite.copy(alpha = 0.95f)
                            )
                        }
                    }

                    // Hand tap icon indicator matching reference overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-10).dp, y = (-8).dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF991B1B).copy(alpha = 0.72f))
                            .border(1.dp, PureWhite.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = "Press and hold SOS",
                            tint = PureWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = PureWhite.copy(alpha = 0.14f), thickness = 1.dp)

            // Bottom Location Sharing Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A3927).copy(alpha = 0.72f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = if (locationSharingOn) LimeAccent else PureWhite.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (locationSharingOn) "Location sharing is ON" else "Location sharing is OFF",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Text(
                        text = "Your live location will be shared during SOS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = locationSharingOn,
                    onCheckedChange = onToggleLocationSharing,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = Color(0xFF3EA748),
                        uncheckedThumbColor = PureWhite,
                        uncheckedTrackColor = Color(0xFF4B5563)
                    ),
                    modifier = Modifier.testTag("sos_location_sharing_switch")
                )
            }
        }
    }
}

@Composable
internal fun QuickEmergencyNumbersSection(
    onDialNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Quick Emergency Numbers",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "24x7 Available",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = LimeAccent
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4ADE80))
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickHelplineCard(
                label = "Ambulance",
                number = "108",
                icon = Icons.Rounded.LocalHospital,
                badgeColor = Color(0xFFE53935),
                onCallClick = { onDialNumber("108") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_call_108")
            )
            QuickHelplineCard(
                label = "Police",
                number = "112",
                icon = Icons.Rounded.LocalPolice,
                badgeColor = Color(0xFF2563EB),
                onCallClick = { onDialNumber("112") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_call_112")
            )
            QuickHelplineCard(
                label = "Fire Brigade",
                number = "101",
                icon = Icons.Rounded.LocalFireDepartment,
                badgeColor = Color(0xFFEA580C),
                onCallClick = { onDialNumber("101") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_call_101")
            )
        }
    }
}

@Composable
private fun QuickHelplineCard(
    label: String,
    number: String,
    icon: ImageVector,
    badgeColor: Color,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onCallClick,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = PureWhite,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = ForestGreenDeep,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = number,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = ForestGreenDeep
            )
            Spacer(modifier = Modifier.height(1.dp))
            // Compact Green Call Pill Button
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF56C35A), Color(0xFF2E8B3D))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "Call $label $number",
                    tint = PureWhite,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
internal fun EmergencyContactCardList(
    contacts: List<EmergencyContact>,
    onCallContact: (EmergencyContact) -> Unit,
    onMessageContact: (EmergencyContact) -> Unit,
    onSetPrimary: (EmergencyContact) -> Unit,
    onEditContact: (EmergencyContact) -> Unit,
    onSendSmsToContact: (EmergencyContact) -> Unit,
    onDeleteContact: (EmergencyContact) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        if (contacts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "No emergency contacts added yet",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
                Text(
                    text = "Tap + Add Emergency Contact below to protect yourself.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                contacts.forEachIndexed { idx, contact ->
                    EmergencyContactRow(
                        contact = contact,
                        onCallClick = { onCallContact(contact) },
                        onMessageClick = { onMessageContact(contact) },
                        onSetPrimary = { onSetPrimary(contact) },
                        onEdit = { onEditContact(contact) },
                        onSendSms = { onSendSmsToContact(contact) },
                        onDelete = { onDeleteContact(contact) }
                    )
                    if (idx < contacts.lastIndex) {
                        HorizontalDivider(
                            color = Color(0xFFEDF2EE),
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyContactRow(
    contact: EmergencyContact,
    onCallClick: () -> Unit,
    onMessageClick: () -> Unit,
    onSetPrimary: () -> Unit,
    onEdit: () -> Unit,
    onSendSms: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(start = 10.dp, end = 2.dp, top = 11.dp, bottom = 11.dp)
            .testTag("emergency_contact_row_${contact.slotIndex}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EmergencyContactAvatar(contact = contact)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = contact.name.ifBlank { "Emergency Contact ${contact.slotIndex}" },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = ForestGreenDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (contact.relation.isNotBlank()) {
                Text(
                    text = contact.relation,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = contact.phone,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = InkPrimary,
                maxLines = 1
            )
            if (contact.isPrimary) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3F7DF),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Primary",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }
        }

        // Tight action cluster preserving 48.dp touch targets while maximizing text width
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Green Call Button (48.dp touch target wrapping 36.dp circle)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCallClick)
                    .testTag("contact_call_${contact.slotIndex}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF7CE05E), Color(0xFF43A047))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call ${contact.name}",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // White Message Button (48.dp touch target wrapping 36.dp circle)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onMessageClick)
                    .testTag("contact_message_${contact.slotIndex}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, Color(0xFFDDE5DF)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Message,
                            contentDescription = "Message ${contact.name}",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            // 3-Dot Overflow Menu (48.dp touch target)
            Box {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { menuExpanded = true }
                        .testTag("contact_menu_${contact.slotIndex}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "More options for ${contact.name}",
                        tint = InkSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                if (!contact.isPrimary) {
                    DropdownMenuItem(
                        text = { Text("Set as Primary") },
                        leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFF16A34A)) },
                        onClick = {
                            menuExpanded = false
                            onSetPrimary()
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Edit Contact") },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Send SMS + Location") },
                    leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onSendSms()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Remove Contact", color = Color(0xFFDC2626)) },
                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Color(0xFFDC2626)) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
        }
    }
}

@Composable
private fun EmergencyContactAvatar(contact: EmergencyContact) {
    val key = contact.avatarKey.lowercase()
    val nameLower = contact.name.lowercase()
    val drawableRes = when {
        key == "priya" || nameLower.contains("priya") -> R.drawable.img_priya_avatar_1797412124877
        key == "ramesh" || nameLower.contains("ramesh") -> R.drawable.img_ramesh_avatar_1797412449484
        key == "ananya" || nameLower.contains("ananya") -> R.drawable.img_ananya_avatar_1797412450797
        else -> null
    }

    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "${contact.name} photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color(0xFF22C55E).copy(alpha = 0.55f), CircleShape)
        )
    } else {
        val initials = contact.name
            .split(" ")
            .filter { it.isNotBlank() && !it.startsWith("Dr", ignoreCase = true) }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "EC" }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = if (key == "rajesh" || nameLower.contains("rajesh")) {
                            listOf(Color(0xFF475569), Color(0xFF1E293B))
                        } else {
                            listOf(ForestGreenPrimary, ForestGreenDeep)
                        }
                    )
                )
                .border(1.5.dp, LimeAccent.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = PureWhite
            )
        }
    }
}

@Composable
internal fun AddEditEmergencyContactDialog(
    initialContact: EmergencyContact?,
    onPickPhoneContact: () -> Unit,
    pickedName: String?,
    pickedPhone: String?,
    onClearPickedContact: () -> Unit,
    onSave: (name: String, relation: String, phone: String, isPrimary: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(initialContact, pickedName) {
        mutableStateOf(pickedName ?: initialContact?.name.orEmpty())
    }
    var relation by remember(initialContact) {
        mutableStateOf(initialContact?.relation?.ifBlank { "Family Member" } ?: "Family Member")
    }
    var phone by remember(initialContact, pickedPhone) {
        mutableStateOf(pickedPhone ?: initialContact?.phone.orEmpty())
    }
    var isPrimary by remember(initialContact) {
        mutableStateOf(initialContact?.isPrimary ?: false)
    }

    val relationPresets = listOf("Wife", "Husband", "Brother", "Father", "Mother", "Family Doctor", "Friend")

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
                    text = if (initialContact == null) "Add Emergency Contact" else "Edit Emergency Contact",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ForestGreenDeep
                )

                OutlinedButton(
                    onClick = {
                        onClearPickedContact()
                        onPickPhoneContact()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Contacts, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Import from Phone Contacts")
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(50) },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_contact_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(18) },
                    label = { Text("Mobile Number") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_contact_phone_input")
                )

                Text(
                    text = "Relation",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ForestGreenDeep
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    relationPresets.forEach { preset ->
                        FilterChip(
                            selected = relation.startsWith(preset, ignoreCase = true),
                            onClick = { relation = preset },
                            label = { Text(preset, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreenDeep,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it.take(36) },
                    label = { Text("Relation Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestGreenSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Primary SOS Contact",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ForestGreenDeep
                            )
                            Text(
                                text = "Auto-called first after 3s SOS hold",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        Switch(
                            checked = isPrimary,
                            onCheckedChange = { isPrimary = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF16A34A))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.trim().length >= 2 && phone.filter { it.isDigit() }.length >= 10) {
                                val finalRel = if (isPrimary && !relation.contains("Primary", ignoreCase = true)) {
                                    "${relation.trim().ifBlank { "Family" }} • Primary Contact"
                                } else {
                                    relation.trim().ifBlank { "Family" }
                                }
                                onSave(name.trim(), finalRel, phone.trim(), isPrimary)
                            }
                        },
                        enabled = name.trim().length >= 2 && phone.filter { it.isDigit() }.length >= 10,
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDeep, contentColor = PureWhite),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("dialog_contact_save_button")
                    ) {
                        Text("Save to Firebase")
                    }
                }
            }
        }
    }
}

@Composable
internal fun EmergencyContactsBottomNavBar(
    onHomeClick: () -> Unit,
    onActivityClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onInsuranceClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 14.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, Color(0xFFE5EFE7)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            EmergencyNavTab(
                icon = Icons.Rounded.Home,
                label = "Home",
                selected = true,
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_nav_home")
            )
            EmergencyNavTab(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                label = "Activity",
                selected = false,
                onClick = onActivityClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_nav_activity")
            )
            EmergencyNavTab(
                icon = Icons.Rounded.CardGiftcard,
                label = "Rewards",
                selected = false,
                onClick = onRewardsClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_nav_rewards")
            )
            EmergencyNavTab(
                icon = Icons.Rounded.VerifiedUser,
                label = "Insurance",
                selected = false,
                onClick = onInsuranceClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_nav_insurance")
            )
            EmergencyNavTab(
                icon = Icons.Rounded.Person,
                label = "Profile",
                selected = false,
                onClick = onProfileClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("emergency_nav_profile")
            )
        }
    }
}

@Composable
private fun EmergencyNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGreen = Color(0xFF0E7A3E)
    val inactiveColor = Color(0xFF6B7280)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFFDDF5D9) else Color.Transparent,
        modifier = modifier.height(54.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeGreen else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) ForestGreenDeep else inactiveColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
