package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SampleData
import com.example.model.*
import com.example.ui.AppStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ZcaretakerUiState

@Composable
fun CaretakerVisitsScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onSubmitInspection: (String, List<ChecklistItem>, String, String, String, Boolean, Boolean, String?) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    var isConductingInspection by remember { mutableStateOf(false) }

    if (isConductingInspection) {
        BackHandler { isConductingInspection = false }
        MonthlyInspectionForm(
            property = prop,
            language = lang,
            lowDataMode = state.lowDataMode,
            onCancel = { isConductingInspection = false },
            onPublish = { checklist, obs, rec, rem, gpsConsent, hasVideo, photoUri ->
                onSubmitInspection(prop.id, checklist, obs, rec, rem, gpsConsent, hasVideo, photoUri)
                isConductingInspection = false
            }
        )
        return
    }

    val pendingApprovals = state.quotes.count { it.approvalStatus == ApprovalStatus.PENDING }
    val openComplaints = state.issues.count { it.status != IssueStatus.DONE }
    val upcomingDeadlines = state.docs.count { !it.isPaidOrActive }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        // Caretaker Overview Strip across assigned properties
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (lang == AppLanguage.EN) "Assigned Operations Summary" else "आज की ज़िम्मेदारियाँ",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (lang == AppLanguage.EN) {
                            "Properties: ${state.properties.size} • Open complaints: $openComplaints • Pending approvals: $pendingApprovals • Due deadlines: $upcomingDeadlines"
                        } else {
                            "प्रॉपर्टी: ${state.properties.size} • खुली शिकायतें: $openComplaints • बाकी मंज़ूरी: $pendingApprovals • आगामी बिल: $upcomingDeadlines"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }
        }

        // Primary CTA: Start Monthly Inspection
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.EN) prop.nameEn else prop.nameHi,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepSageInk
                    )
                    Text(
                        text = "${AppStrings.nextVisit.get(lang)}: ${prop.nextVisitDate}\n${if (lang == AppLanguage.EN) "Rent" else "किराया"}: ${AppStrings.rentStatus(prop.rentStatus, lang)} (${formatInr(prop.monthlyRentInr)})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = DeepSageInk
                    )
                    Button(
                        onClick = { isConductingInspection = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("start_inspection_button")
                    ) {
                        Icon(Icons.Filled.FactCheck, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.startInspection.get(lang), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // Recent Activity Timeline for this property
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.timelineTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                    state.timeline.filter { it.propertyId == prop.id }.take(4).forEach { act ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("${act.timestamp} • ${act.responsibleUser}", style = MaterialTheme.typography.labelMedium, color = CalmTeal)
                                Text(if (lang == AppLanguage.EN) act.summaryEn else act.summaryHi, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyInspectionForm(
    property: Property,
    language: AppLanguage,
    lowDataMode: Boolean,
    onCancel: () -> Unit,
    onPublish: (List<ChecklistItem>, String, String, String, Boolean, Boolean, String?) -> Unit
) {
    var checklist by remember { mutableStateOf(SampleData.defaultChecklist()) }
    var observations by remember { mutableStateOf("") }
    var recommendations by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var gpsConsent by remember { mutableStateOf(true) }
    var includeVideo by remember { mutableStateOf(true) }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        pickedPhotoUri = uri?.toString()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.EN) "9-Point Digital Inspection" else "9-बिंदु डिजिटल निरीक्षण",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = if (language == AppLanguage.EN) property.nameEn else property.nameHi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(onClick = onCancel) { Text(AppStrings.cancel.get(language)) }
            }
        }

        // Consent-Based GPS Notice (Section 14 & 17)
        item {
            Surface(color = SoftSageMist, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = gpsConsent, onCheckedChange = { gpsConsent = it })
                        Column {
                            Text(
                                text = if (language == AppLanguage.EN) "Record GPS coordinates (with permission)" else "अनुमति के साथ GPS लोकेशन जोड़ें",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepSageInk
                            )
                            Text(
                                text = if (language == AppLanguage.EN) {
                                    "Simulated demo GPS • Recorded with consent only; not standalone proof of presence."
                                } else {
                                    "सिमुलेटेड डेमो GPS • केवल अनुमति से दर्ज होता है।"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }

        // 4-State Checklist Items (Good / Needs Attention / Urgent / Not Checked)
        items(checklist, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (language == AppLanguage.EN) item.titleEn else item.titleHi,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ChecklistState.entries.forEach { st ->
                            val selected = item.state == st
                            val (selBg, selFg) = when (st) {
                                ChecklistState.GOOD -> StatusGoodBg to StatusGoodFg
                                ChecklistState.NEEDS_ATTENTION -> StatusAttentionBg to StatusAttentionFg
                                ChecklistState.URGENT -> StatusUrgentBg to StatusUrgentFg
                                ChecklistState.NOT_CHECKED -> MaterialTheme.colorScheme.surfaceVariant to InkSecondary
                            }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    checklist = checklist.map { if (it.id == item.id) it.copy(state = st) else it }
                                },
                                label = { Text(AppStrings.checklistState(st, language)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = selBg,
                                    selectedLabelColor = selFg
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                            )
                        }
                    }
                }
            }
        }

        // Media + Report Sections + Publish
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(Icons.Outlined.AddAPhoto, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (pickedPhotoUri != null) "Photo ✓" else AppStrings.addPhoto.get(language))
                        }
                        FilterChip(
                            selected = includeVideo,
                            onClick = { includeVideo = !includeVideo },
                            label = { Text(if (language == AppLanguage.EN) "Short Video ✓" else "छोटा वीडियो ✓") },
                            modifier = Modifier.defaultMinSize(minHeight = 50.dp)
                        )
                    }
                    if (lowDataMode) {
                        Text(
                            text = if (language == AppLanguage.EN) "Compressed upload (~88 KB demo)" else "कम डेटा संपीड़न (~88 KB)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedTextField(
                        value = observations,
                        onValueChange = { observations = it },
                        label = { Text(if (language == AppLanguage.EN) "Important observations" else "मुख्य अवलोकन") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = recommendations,
                        onValueChange = { recommendations = it },
                        label = { Text(if (language == AppLanguage.EN) "Maintenance recommendations" else "रखरखाव सुझाव") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text(if (language == AppLanguage.EN) "Caretaker remarks" else "केयरटेकर टिप्पणी") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onPublish(checklist, observations, recommendations, remarks, gpsConsent, includeVideo, pickedPhotoUri) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).testTag("publish_inspection_button")
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.publishReport.get(language), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CaretakerRepairsScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onAdvanceIssue: (String, String) -> Unit,
    onSubmitQuote: (String, String, String, String, Int, String, String?) -> Unit,
    onCompleteRepair: (String, Int, String, String, String?) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    val issues = state.issues.filter { it.propertyId == prop.id }
    val quotes = state.quotes.filter { it.propertyId == prop.id }

    var problemDesc by remember { mutableStateOf("") }
    var proposedRepair by remember { mutableStateOf("") }
    var contractorDetails by remember { mutableStateOf("") }
    var quoteAmountText by remember { mutableStateOf("") }
    var etaDate by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        pickedPhotoUri = uri?.toString()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        item {
            Text(
                text = if (lang == AppLanguage.EN) "Open Tenant Complaints" else "किरायेदार शिकायतें",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(issues, key = { it.id }) { issue ->
            var comment by remember(issue.id) { mutableStateOf("") }
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (lang == AppLanguage.EN) issue.titleEn else issue.titleHi, style = MaterialTheme.typography.titleMedium)
                    Text(issue.description, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    IssueProgressStepper(issue.status, lang)
                    if (issue.status != IssueStatus.DONE) {
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            label = { Text(if (lang == AppLanguage.EN) "Repair comment (optional)" else "टिप्पणी (वैकल्पिक)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                onAdvanceIssue(issue.id, comment)
                                comment = ""
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("advance_issue_${issue.id}")
                        ) {
                            Icon(Icons.Filled.ArrowForward, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.advanceStatus.get(lang), fontWeight = FontWeight.Bold)
                        }
                    } else {
                        StatusPill(AppStrings.issueStatus(IssueStatus.DONE, lang), StatusGoodBg, StatusGoodFg)
                    }
                }
            }
        }

        // Submit Repair Quotation
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(AppStrings.sendQuote.get(lang), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (lang == AppLanguage.EN) {
                            "Owner pre-approved limit: ${if (prop.autoApproveLimitInr == 0) "Explicit approval for all" else formatInr(prop.autoApproveLimitInr)}"
                        } else {
                            "मालिक की ऑटो-मंज़ूरी सीमा: ${if (prop.autoApproveLimitInr == 0) "सभी के लिए अनुमति" else formatInr(prop.autoApproveLimitInr)}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = problemDesc,
                        onValueChange = { problemDesc = it },
                        label = { Text(if (lang == AppLanguage.EN) "Problem description" else "समस्या विवरण") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = proposedRepair,
                        onValueChange = { proposedRepair = it },
                        label = { Text(if (lang == AppLanguage.EN) "Proposed repair" else "प्रस्तावित मरम्मत") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = contractorDetails,
                        onValueChange = { contractorDetails = it },
                        label = { Text(if (lang == AppLanguage.EN) "Contractor name & phone" else "ठेकेदार नाम और फ़ोन") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = quoteAmountText,
                            onValueChange = { quoteAmountText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(if (lang == AppLanguage.EN) "Quoted ₹" else "राशि ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = etaDate,
                            onValueChange = { etaDate = it },
                            label = { Text(if (lang == AppLanguage.EN) "Completion ETA" else "अनुमानित तारीख") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.defaultMinSize(minHeight = 50.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (pickedPhotoUri != null) "✓" else AppStrings.addPhoto.get(lang))
                        }
                        Button(
                            onClick = {
                                val amt = quoteAmountText.toIntOrNull() ?: 0
                                if (problemDesc.isNotBlank() && amt > 0) {
                                    onSubmitQuote(prop.id, problemDesc, proposedRepair, contractorDetails, amt, etaDate, pickedPhotoUri)
                                    problemDesc = ""
                                    proposedRepair = ""
                                    contractorDetails = ""
                                    quoteAmountText = ""
                                    etaDate = ""
                                    pickedPhotoUri = null
                                }
                            },
                            enabled = problemDesc.isNotBlank() && (quoteAmountText.toIntOrNull() ?: 0) > 0,
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp).testTag("submit_quote_button")
                        ) {
                            Text(if (lang == AppLanguage.EN) "Submit Quotation" else "कोटेशन भेजें", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Complete Approved Repairs with Final Receipt, Actual Expense & After Photo
        items(quotes.filter { it.approvalStatus == ApprovalStatus.APPROVED || it.approvalStatus == ApprovalStatus.AUTO_APPROVED }, key = { it.id }) { q ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (lang == AppLanguage.EN) q.problemDescriptionEn else q.problemDescriptionHi, style = MaterialTheme.typography.titleMedium)
                        Text(formatInr(q.actualExpenseInr ?: q.quotedAmountInr), style = MaterialTheme.typography.titleMedium, color = CalmTeal)
                    }
                    if (q.afterPhoto == null) {
                        FilledTonalButton(
                            onClick = { onCompleteRepair(q.id, q.quotedAmountInr, "BILL-${(100..999).random()}", "Repaired cleanly & tested.", null) },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(if (lang == AppLanguage.EN) "Upload Final Receipt & After-Photo" else "अंतिम रसीद और बाद की फ़ोटो जोड़ें")
                        }
                    } else {
                        StatusPill(if (lang == AppLanguage.EN) "Completed • Receipt #${q.receiptNumber}" else "पूर्ण • रसीद #${q.receiptNumber}", StatusGoodBg, StatusGoodFg)
                    }
                }
            }
        }
    }
}

@Composable
fun CaretakerMoneyVacancyScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onAddLedgerEntry: (String, String, LedgerType, Int, String) -> Unit,
    onAddAuditCorrection: (String, String, Int) -> Unit,
    onToggleVacancy: (String) -> Unit,
    onUpdateVacancyChecklist: (String, Boolean, Boolean) -> Unit,
    onAddTenantLead: (String, String, String) -> Unit,
    onOnboardNewTenant: (String, String, String, Int) -> Unit,
    onSelectPlan: (String, ServicePlanOption) -> Unit,
    onMarkPlanPaid: (String) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var refText by remember { mutableStateOf("") }
    var entryType by remember { mutableStateOf(LedgerType.REPAIR_EXPENSE) }

    var newTenantName by remember { mutableStateOf("") }
    var newTenantPhone by remember { mutableStateOf("") }
    var newTenantRent by remember { mutableStateOf(prop.monthlyRentInr.toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        // Record Rent or Expense (Audit-Locked)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(AppStrings.logExpense.get(lang), style = MaterialTheme.typography.titleLarge)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            LedgerType.RENT_INCOME to "Rent Received",
                            LedgerType.REPAIR_EXPENSE to "Repair",
                            LedgerType.MAINTENANCE_CHARGE to "Maintenance",
                            LedgerType.CLEANING_EXPENSE to "Cleaning",
                            LedgerType.SOCIETY_CHARGE to "Society",
                            LedgerType.MISC_EXPENSE to "Misc"
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = entryType == type,
                                onClick = { entryType = type },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (lang == AppLanguage.EN) "Description" else "विवरण") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = refText,
                            onValueChange = { refText = it },
                            label = { Text(if (lang == AppLanguage.EN) "Payment/Receipt Ref" else "रेफरेंस / रसीद") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Button(
                        onClick = {
                            val amt = amountText.toIntOrNull() ?: 0
                            if (title.isNotBlank() && amt > 0) {
                                onAddLedgerEntry(prop.id, title, entryType, amt, refText)
                                title = ""
                                amountText = ""
                                refText = ""
                            }
                        },
                        enabled = title.isNotBlank() && (amountText.toIntOrNull() ?: 0) > 0,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
                    ) {
                        Text(if (lang == AppLanguage.EN) "Save Audit-Locked Record" else "ऑडिट-लॉक रिकॉर्ड सेव करें", fontWeight = FontWeight.Bold)
                    }

                    // Show immutable record audit correction demo button for latest entry
                    val latestEntry = state.ledger.firstOrNull { it.propertyId == prop.id }
                    if (latestEntry != null) {
                        OutlinedButton(
                            onClick = { onAddAuditCorrection(latestEntry.id, "Adjustment entry", 100) },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp)
                        ) {
                            Text(if (lang == AppLanguage.EN) "Log Audit Correction (+₹100) • Preserves Original" else "ऑडिट सुधार जोड़ें (मूल सुरक्षित)")
                        }
                    }
                }
            }
        }

        // Vacancy Mode & New Tenant Onboarding
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(AppStrings.vacancyModeTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                        Switch(checked = prop.vacancy.isVacant, onCheckedChange = { onToggleVacancy(prop.id) })
                    }
                    if (prop.vacancy.isVacant) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prop.vacancy.cleaningDone,
                                onClick = { onUpdateVacancyChecklist(prop.id, !prop.vacancy.cleaningDone, prop.vacancy.readyForRent) },
                                label = { Text("Cleaning Done") }
                            )
                            FilterChip(
                                selected = prop.vacancy.readyForRent,
                                onClick = { onUpdateVacancyChecklist(prop.id, prop.vacancy.cleaningDone, !prop.vacancy.readyForRent) },
                                label = { Text("Ready for Rent") }
                            )
                        }
                        HorizontalDivider()
                        Text(if (lang == AppLanguage.EN) "Onboard New Tenant (Keeps History Intact)" else "नया किरायेदार जोड़ें (इतिहास सुरक्षित)", style = MaterialTheme.typography.labelLarge)
                        OutlinedTextField(value = newTenantName, onValueChange = { newTenantName = it }, label = { Text("Tenant Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = newTenantPhone, onValueChange = { newTenantPhone = it }, label = { Text("Phone") }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = newTenantRent, onValueChange = { newTenantRent = it.filter { c -> c.isDigit() } }, label = { Text("Rent ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Button(
                            onClick = {
                                onOnboardNewTenant(prop.id, newTenantName, newTenantPhone, newTenantRent.toIntOrNull() ?: prop.monthlyRentInr)
                                newTenantName = ""
                                newTenantPhone = ""
                            },
                            enabled = newTenantName.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text(if (lang == AppLanguage.EN) "Complete Move-In Onboarding" else "नया किरायेदार चालू करें") }
                    }
                }
            }
        }

        // Configurable Client Service Plan Management (Section 13)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (lang == AppLanguage.EN) "Client & Configurable Service Plan" else "क्लाइंट और सेवा प्लान प्रबंधन", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Client: ${prop.servicePlan.clientName} • Properties: ${prop.servicePlan.propertyCount} • Start: ${prop.servicePlan.startDate} • Renewal: ${prop.servicePlan.renewalDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.availablePlans.forEach { option ->
                            FilterChip(
                                selected = prop.servicePlan.planId == option.id,
                                onClick = { onSelectPlan(prop.id, option) },
                                label = { Text("${if (lang == AppLanguage.EN) option.nameEn else option.nameHi} (${formatInr(option.monthlyFeeInr)})") }
                            )
                        }
                    }
                    if (!prop.servicePlan.isPaidThisMonth) {
                        Button(onClick = { onMarkPlanPaid(prop.id) }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                            Text(if (lang == AppLanguage.EN) "Record Monthly Service Fee (${formatInr(prop.servicePlan.monthlyFeeInr)})" else "मासिक शुल्क दर्ज करें")
                        }
                    } else {
                        StatusPill(if (lang == AppLanguage.EN) "This Month Paid" else "इस माह का भुगतान प्राप्त", StatusGoodBg, StatusGoodFg)
                    }
                    Text(
                        text = "History: ${prop.servicePlan.serviceHistory.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}
