package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.AppStrings
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

@Composable
fun ZcaretakerTopHeader(
    language: AppLanguage,
    activeRole: UserRole,
    lowDataMode: Boolean,
    emergencyBanner: String?,
    onToggleLanguage: () -> Unit,
    onToggleLowData: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onOpenEmergency: () -> Unit,
    onDismissEmergencyBanner: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CalmTeal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "ZCaretaker logo",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ZCaretaker",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = AppStrings.tagline.get(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onToggleLanguage,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("language_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = "Switch language",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (language == AppLanguage.EN) "हिंदी" else "EN",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onOpenEmergency,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusUrgentFg,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("emergency_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = AppStrings.emergencyBtn.get(language),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("SOS", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Honest Prototype & Low-Data Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AppStrings.prototypeBadge.get(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lowDataMode) "2G: ON" else "Sync",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleLowData() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("low_data_toggle")
                )
            }

            Spacer(Modifier.height(8.dp))

            // 3-Role Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                UserRole.entries.forEach { role ->
                    val selected = role == activeRole
                    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .clickable { onSwitchRole(role) }
                            .testTag("role_tab_${role.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = AppStrings.roleLabel(role, language),
                            style = MaterialTheme.typography.labelLarge,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = emergencyBanner != null) {
                if (emergencyBanner != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = StatusUrgentBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StatusUrgentFg.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = StatusUrgentFg)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = emergencyBanner,
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusUrgentFg,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onDismissEmergencyBanner) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss alert", tint = StatusUrgentFg)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PropertySelectorStrip(
    properties: List<Property>,
    selectedPropertyId: String,
    language: AppLanguage,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        properties.forEach { prop ->
            val selected = prop.id == selectedPropertyId
            val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(prop.id) }
                    .testTag("property_card_${prop.id}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                tonalElevation = if (selected) 2.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = prop.heroDrawable),
                        contentDescription = prop.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.EN) prop.nameEn else prop.nameHi,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        val dotColor = when {
                            prop.status == PropertyStatus.URGENT -> StatusUrgentFg
                            prop.vacancy.isVacant -> SlateTrust
                            prop.status == PropertyStatus.NEEDS_ATTENTION -> StatusAttentionFg
                            else -> StatusGoodFg
                        }
                        val subLabel = if (prop.vacancy.isVacant) {
                            if (language == AppLanguage.EN) "Vacant" else "खाली"
                        } else AppStrings.propertyStatus(prop.status, language)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = subLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = dotColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    bgColor: Color,
    fgColor: Color,
    icon: ImageVector? = null
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor
            )
        }
    }
}

@Composable
fun ProofPhotoThumbnail(
    photo: PhotoProof,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.width(142.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            when {
                photo.pickedUri != null -> {
                    AsyncImage(
                        model = photo.pickedUri,
                        contentDescription = photo.labelEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                photo.drawableRes != null -> {
                    Image(
                        painter = painterResource(id = photo.drawableRes),
                        contentDescription = photo.labelEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = "${photo.compressedSizeKb} KB",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (language == AppLanguage.EN) photo.labelEn else photo.labelHi,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IssueProgressStepper(
    currentStatus: IssueStatus,
    language: AppLanguage
) {
    val steps = listOf(IssueStatus.REPORTED, IssueStatus.SEEN, IssueStatus.FIXING, IssueStatus.DONE)
    val currentIndex = steps.indexOf(currentStatus)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, step ->
            val reached = index <= currentIndex
            val activeBg = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            val textColor = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(activeBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (reached) {
                        Icon(
                            imageVector = if (index < currentIndex || currentStatus == IssueStatus.DONE) Icons.Filled.Check else Icons.Filled.Circle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = AppStrings.issueStatus(step, language),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (index == currentIndex) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(3.dp)
                        .offset(y = (-10).dp)
                        .background(
                            if (index < currentIndex) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }
    }
}

@Composable
fun EmergencyAlertDialog(
    property: Property,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onTrigger: (EmergencyType, String) -> Unit
) {
    var selectedType by remember { mutableStateOf(EmergencyType.MAJOR_WATER_LEAKAGE) }
    var locationNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = StatusUrgentFg,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                text = AppStrings.emergencyTitle.get(language),
                style = MaterialTheme.typography.titleLarge,
                color = StatusUrgentFg
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${if (language == AppLanguage.EN) property.nameEn else property.nameHi}\n${AppStrings.emergencySub.get(language)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(color = StatusUrgentBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "Emergency Contacts: Police 112 • Fire 101 • Caretaker ${property.caretakerPhone} • Owner ${property.ownerPhone}",
                        style = MaterialTheme.typography.labelMedium,
                        color = StatusUrgentFg,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                EmergencyType.entries.forEach { type ->
                    val chosen = type == selectedType
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedType = type }
                            .testTag("emergency_type_${type.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) StatusUrgentBg else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) StatusUrgentFg else MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = chosen, onClick = { selectedType = type })
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = AppStrings.emergencyType(type, language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = locationNote,
                    onValueChange = { locationNote = it },
                    label = { Text(if (language == AppLanguage.EN) "Exact spot / note (optional)" else "स्थान / नोट (वैकल्पिक)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onTrigger(selectedType, locationNote) },
                colors = ButtonDefaults.buttonColors(containerColor = StatusUrgentFg),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_emergency_button")
            ) {
                Text(AppStrings.sendAlertNow.get(language), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(AppStrings.cancel.get(language))
            }
        }
    )
}

@Composable
fun WalkthroughVideoDialog(
    report: InspectionReport,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (language == AppLanguage.EN) "Monthly Walkthrough Video (Preview)" else "मासिक निरीक्षण वीडियो (प्रीव्यू)",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(CalmTealDark, CalmTeal))),
                    contentAlignment = Alignment.Center
                ) {
                    report.photos.firstOrNull()?.drawableRes?.let { res ->
                        Image(
                            painter = painterResource(id = res),
                            contentDescription = "Video frame",
                            contentScale = ContentScale.Crop,
                            alpha = 0.45f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Play video", tint = CalmTeal, modifier = Modifier.size(32.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "00:${report.videoDurationSec} • Demo Preview Clip",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "🕒 ${report.timestampLabel}\n📍 ${report.gpsLocation}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(if (language == AppLanguage.EN) "Done" else "बंद करें")
            }
        }
    )
}
