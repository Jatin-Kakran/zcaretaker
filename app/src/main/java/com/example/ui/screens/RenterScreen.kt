package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.AppStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ZcaretakerUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RenterScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onReportIssue: (String, IssueCategory, String, String?) -> Unit,
    onOpenEmergency: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val lang = state.language
    val context = LocalContext.current
    val occupiedProps = state.properties.filter { it.renterName != null }.ifEmpty { state.properties }
    val prop = occupiedProps.firstOrNull { it.id == state.selectedPropertyId } ?: occupiedProps.first()
    val myIssues = state.issues.filter { it.propertyId == prop.id }

    var selectedCategory by remember { mutableStateOf(IssueCategory.PLUMBING) }
    var description by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        pickedPhotoUri = uri?.toString()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (occupiedProps.size > 1) {
            item {
                PropertySelectorStrip(occupiedProps, prop.id, lang, onSelectProperty)
            }
        }

        // Property Identification + Zero-Signup Link Access
        item {
            Surface(color = SoftSageMist, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CalmTeal)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${prop.renterName ?: "Renter"} • ${if (lang == AppLanguage.EN) prop.nameEn else prop.nameHi}",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepSageInk
                        )
                    }
                    Text(
                        text = AppStrings.renterHeaderSub.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepSageInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prop.renterShareLink,
                            style = MaterialTheme.typography.labelMedium,
                            color = CalmTeal,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "ZCaretaker Renter Tracking Link (${prop.nameEn}): ${prop.renterShareLink}")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Renter Link"))
                            onShowMessage(if (lang == AppLanguage.EN) "Share sheet opened for property link" else "लिंक शेयर खुला")
                        }) {
                            Text(if (lang == AppLanguage.EN) "Share Link" else "लिंक शेयर")
                        }
                    }
                }
            }
        }

        // 30-Second Issue Report Card (All 7 Categories)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(AppStrings.whatIsWrong.get(lang), style = MaterialTheme.typography.headlineSmall)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IssueCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = cat == selectedCategory,
                                onClick = { selectedCategory = cat },
                                leadingIcon = { Icon(categoryIcon(cat), contentDescription = null, modifier = Modifier.size(18.dp)) },
                                label = { Text(AppStrings.issueCategory(cat, lang), style = MaterialTheme.typography.labelLarge) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(AppStrings.describeShort.get(lang)) },
                        placeholder = {
                            Text(if (lang == AppLanguage.EN) "e.g. Bathroom tap is leaking" else "जैसे: बाथरूम का नल टपक रहा है")
                        },
                        modifier = Modifier.fillMaxWidth().testTag("renter_issue_input"),
                        minLines = 2
                    )

                    OutlinedButton(
                        onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("renter_add_photo_button")
                    ) {
                        Icon(Icons.Outlined.AddAPhoto, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (pickedPhotoUri != null) {
                                if (lang == AppLanguage.EN) "Photo Attached ✓" else "फ़ोटो जुड़ गया ✓"
                            } else AppStrings.addPhoto.get(lang),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = {
                            onReportIssue(prop.id, selectedCategory, description, pickedPhotoUri)
                            description = ""
                            pickedPhotoUri = null
                        },
                        enabled = description.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 58.dp).testTag("renter_submit_issue_button")
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.sendToCaretaker.get(lang), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // Repair Progress Tracker (Reported -> Seen -> Fixing -> Done)
        item {
            Text(
                text = if (lang == AppLanguage.EN) "Your Issue Progress" else "आपकी शिकायत की स्थिति",
                style = MaterialTheme.typography.titleLarge
            )
        }
        if (myIssues.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = StatusGoodBg)) {
                    Text(
                        text = if (lang == AppLanguage.EN) "No issues reported for ${prop.nameEn} yet." else "अभी कोई समस्या रिपोर्ट नहीं की गई है।",
                        style = MaterialTheme.typography.bodyLarge,
                        color = StatusGoodFg,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(myIssues, key = { it.id }) { issue -> IssueDetailCard(issue, lang) }
        }

        // Emergency Quick Card
        item {
            OutlinedButton(
                onClick = onOpenEmergency,
                border = BorderStroke(1.5.dp, StatusUrgentFg),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusUrgentFg),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 54.dp)
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == AppLanguage.EN) "Urgent Emergency Alert (Fire / Leak / Break-in)" else "आपातकालीन अलर्ट (आग / रिसाव / सुरक्षा)",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun categoryIcon(cat: IssueCategory): ImageVector = when (cat) {
    IssueCategory.PLUMBING -> Icons.Outlined.Plumbing
    IssueCategory.ELECTRICITY -> Icons.Outlined.ElectricalServices
    IssueCategory.WATER_LEAKAGE -> Icons.Outlined.WaterDrop
    IssueCategory.STRUCTURAL_DAMAGE -> Icons.Outlined.Foundation
    IssueCategory.LOCKS_SECURITY -> Icons.Outlined.Lock
    IssueCategory.CLEANING -> Icons.Outlined.CleaningServices
    IssueCategory.OTHER -> Icons.Outlined.Build
}
