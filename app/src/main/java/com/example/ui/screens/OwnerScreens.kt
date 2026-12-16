package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.AppStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PdfExporter
import com.example.viewmodel.ZcaretakerUiState

@Composable
fun OwnerHomeScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onApproveQuote: (String, Boolean) -> Unit,
    onUpdateAutoLimit: (String, Int) -> Unit,
    onJumpToIssues: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    val context = LocalContext.current
    var showVideoDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    val openIssuesCount = state.issues.count { it.propertyId == prop.id && it.status != IssueStatus.DONE }
    val pendingQuotes = state.quotes.filter { it.propertyId == prop.id && it.approvalStatus == ApprovalStatus.PENDING }
    val upcomingDeadlines = state.docs.count { it.propertyId == prop.id && !it.isPaidOrActive }
    val latestActivity = state.timeline.firstOrNull { it.propertyId == prop.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        // Hero Property Status Card — everything important on one screen
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    ) {
                        Image(
                            painter = painterResource(id = prop.heroDrawable),
                            contentDescription = prop.nameEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                    )
                                )
                        )
                        val (statusBg, statusFg, statusIcon) = when (prop.status) {
                            PropertyStatus.GOOD -> Triple(StatusGoodBg, StatusGoodFg, Icons.Filled.CheckCircle)
                            PropertyStatus.NEEDS_ATTENTION -> Triple(StatusAttentionBg, StatusAttentionFg, Icons.Filled.Info)
                            PropertyStatus.URGENT -> Triple(StatusUrgentBg, StatusUrgentFg, Icons.Filled.Warning)
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            StatusPill(
                                text = AppStrings.propertyStatus(prop.status, lang),
                                bgColor = statusBg,
                                fgColor = statusFg,
                                icon = statusIcon
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.EN) prop.nameEn else prop.nameHi,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "${if (lang == AppLanguage.EN) prop.locationEn else prop.locationHi} • ${prop.ownerTimezoneNote}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // One-Glance Summary Grid
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlanceStatTile(
                                title = AppStrings.lastInspection.get(lang),
                                value = prop.lastInspectionDate,
                                subtitle = "${AppStrings.nextVisit.get(lang)}: ${prop.nextVisitDate}",
                                icon = Icons.Outlined.CalendarMonth,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.weight(1f)
                            )
                            val rentVal = when (prop.rentStatus) {
                                RentStatus.VACANT -> AppStrings.rentStatus(RentStatus.VACANT, lang)
                                else -> "${formatInr(prop.monthlyRentInr)} • ${AppStrings.rentStatus(prop.rentStatus, lang)}"
                            }
                            val rentSub = when {
                                prop.vacancy.isVacant -> if (lang == AppLanguage.EN) "Searching tenant" else "किरायेदार खोज"
                                prop.rentStatus == RentStatus.RECEIVED -> "${prop.renterName ?: ""} • ${prop.rentPaidDate ?: ""}"
                                else -> "${prop.renterName ?: ""} • ${prop.rentReference ?: ""}"
                            }
                            GlanceStatTile(
                                title = AppStrings.thisMonthRent.get(lang),
                                value = rentVal,
                                subtitle = rentSub,
                                icon = Icons.Outlined.AccountBalanceWallet,
                                containerColor = if (prop.rentStatus == RentStatus.RECEIVED) StatusGoodBg else StatusAttentionBg.copy(alpha = 0.65f),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlanceStatTile(
                                title = AppStrings.openIssues.get(lang),
                                value = if (openIssuesCount == 0) {
                                    if (lang == AppLanguage.EN) "None" else "कोई नहीं"
                                } else {
                                    if (lang == AppLanguage.EN) "$openIssuesCount Open" else "$openIssuesCount खुली"
                                },
                                subtitle = if (lang == AppLanguage.EN) {
                                    "Approvals: ${pendingQuotes.size} • Due docs: $upcomingDeadlines"
                                } else {
                                    "मंज़ूरी: ${pendingQuotes.size} • आगामी बिल: $upcomingDeadlines"
                                },
                                icon = Icons.Outlined.Build,
                                containerColor = if (openIssuesCount > 0 || pendingQuotes.isNotEmpty()) StatusAttentionBg else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onJumpToIssues() }
                            )
                            GlanceStatTile(
                                title = if (lang == AppLanguage.EN) "Current Tenant" else "वर्तमान किरायेदार",
                                value = prop.renterName ?: if (lang == AppLanguage.EN) "Vacant" else "खाली",
                                subtitle = prop.renterPhone ?: if (lang == AppLanguage.EN) "Ready to lease" else "किराये के लिए तैयार",
                                icon = Icons.Outlined.Person,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (latestActivity != null) {
                            Surface(
                                color = SoftSageMist.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.History, contentDescription = null, tint = CalmTeal, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${if (lang == AppLanguage.EN) "Latest" else "ताज़ा गतिविधि"}: ${if (lang == AppLanguage.EN) latestActivity.summaryEn else latestActivity.summaryHi}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepSageInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ONE PRIMARY ACTION: Pending Repair Approval (Prominent APPROVE / REJECT)
        if (pendingQuotes.isNotEmpty()) {
            val quote = pendingQuotes.first()
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmAmberMist),
                    border = BorderStroke(1.5.dp, WarmTerracotta)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = WarmAmberInk)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = AppStrings.pendingApprovalHeading.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmAmberInk
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (lang == AppLanguage.EN) quote.problemDescriptionEn else quote.problemDescriptionHi,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Text(
                            text = "${if (lang == AppLanguage.EN) quote.proposedRepairEn else quote.proposedRepairHi} • ${quote.contractorDetails}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmAmberInk
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${formatInr(quote.quotedAmountInr)}  •  ETA: ${quote.estimatedCompletionDate}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = WarmAmberInk
                        )
                        quote.beforePhoto?.let { photo ->
                            Spacer(Modifier.height(10.dp))
                            ProofPhotoThumbnail(photo = photo, language = lang)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onApproveQuote(quote.id, false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("reject_quote_button"),
                                border = BorderStroke(1.5.dp, StatusUrgentFg),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusUrgentFg)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.reject.get(lang), fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onApproveQuote(quote.id, true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("approve_quote_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGoodFg)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.approve.get(lang), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 1-Minute Monthly Inspection Report (All 8 Required Sections)
        item {
            val insp = prop.latestInspection
            val goodCount = insp.checklist.count { it.state == ChecklistState.GOOD }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.oneMinReport.get(lang), style = MaterialTheme.typography.titleLarge)
                            Text("${insp.monthLabel} • ${insp.timestampLabel}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        StatusPill("$goodCount/${insp.checklist.size} Good", StatusGoodBg, StatusGoodFg)
                    }

                    // Consent-based GPS note (never misleading)
                    Surface(color = SoftSageMist.copy(alpha = 0.55f), shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "👤 ${insp.caretakerName}  •  📍 ${insp.gpsLocation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepSageInk,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    ReportBullet(
                        label = if (lang == AppLanguage.EN) "Observations" else "मुख्य अवलोकन",
                        body = if (lang == AppLanguage.EN) insp.observationsEn else insp.observationsHi
                    )
                    ReportBullet(
                        label = if (lang == AppLanguage.EN) "Recommendations" else "रखरखाव सुझाव",
                        body = if (lang == AppLanguage.EN) insp.recommendationsEn else insp.recommendationsHi
                    )
                    ReportBullet(
                        label = if (lang == AppLanguage.EN) "Urgent Issues" else "तुरंत ध्यान देने योग्य",
                        body = if (lang == AppLanguage.EN) insp.urgentIssuesEn else insp.urgentIssuesHi
                    )
                    ReportBullet(
                        label = if (lang == AppLanguage.EN) "Caretaker Remarks" else "केयरटेकर टिप्पणी",
                        body = if (lang == AppLanguage.EN) insp.caretakerRemarksEn else insp.caretakerRemarksHi
                    )

                    if (insp.photos.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            insp.photos.forEach { ProofPhotoThumbnail(it, lang) }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (insp.hasWalkthroughVideo) {
                            OutlinedButton(
                                onClick = { showVideoDialog = true },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Filled.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (lang == AppLanguage.EN) "Video" else "वीडियो")
                            }
                        }
                        OutlinedButton(
                            onClick = { showHistoryDialog = true },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.EN) "History" else "इतिहास")
                        }
                        Button(
                            onClick = {
                                val res = PdfExporter.generateAndShareInspectionPdf(context, prop, lang)
                                onShowMessage(res.getOrElse { it.message ?: "PDF Error" })
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("download_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                }
            }
        }

        if (prop.vacancy.isVacant) {
            item { VacancySummaryCard(vacancy = prop.vacancy, language = lang) }
        }

        // Pre-Approved Repair Spending Limit Policy
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == AppLanguage.EN) "Pre-Approved Repair Limit Policy" else "ऑटो-मंज़ूरी मरम्मत सीमा",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (lang == AppLanguage.EN) {
                            "Repairs under this limit proceed automatically. Higher quotes require your approval."
                        } else {
                            "इस सीमा से कम काम अपने आप आगे बढ़ेंगे। अधिक खर्च पर आपकी मंज़ूरी ज़रूरी है।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0, 500, 2000, 5000).forEach { limit ->
                            FilterChip(
                                selected = prop.autoApproveLimitInr == limit,
                                onClick = { onUpdateAutoLimit(prop.id, limit) },
                                label = {
                                    Text(
                                        text = if (limit == 0) {
                                            if (lang == AppLanguage.EN) "Approve All" else "सभी पूछें"
                                        } else formatInr(limit),
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showVideoDialog) {
        WalkthroughVideoDialog(prop.latestInspection, lang) { showVideoDialog = false }
    }
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text(if (lang == AppLanguage.EN) "Saved Inspection History" else "निरीक्षण इतिहास") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val all = listOf(prop.latestInspection) + prop.inspectionHistory
                    all.forEach { r ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("${r.monthLabel} • ${r.overallCondition.name}", style = MaterialTheme.typography.labelLarge)
                                Text(r.timestampLabel, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                Text(if (lang == AppLanguage.EN) r.observationsEn else r.observationsHi, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showHistoryDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun ReportBullet(label: String, body: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = CalmTeal)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun GlanceStatTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            }
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Bold)
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            }
        }
    }
}

@Composable
fun VacancySummaryCard(vacancy: VacancyState, language: AppLanguage) {
    val refund = (vacancy.totalDepositInr - vacancy.deductionInr).coerceAtLeast(0)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateMist.copy(alpha = 0.6f)),
        border = BorderStroke(1.dp, SlateTrust.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.HomeWork, contentDescription = null, tint = SlateTrust)
                Spacer(Modifier.width(8.dp))
                Text(AppStrings.vacancyModeTitle.get(language), style = MaterialTheme.typography.titleLarge, color = SlateInk)
            }
            Text(
                text = if (language == AppLanguage.EN) {
                    "Move-out (${vacancy.previousTenant}, ${vacancy.moveOutDate}) • Inspection: ${if (vacancy.moveOutInspectionDone) "Done" else "Pending"} • Cleaning: ${if (vacancy.cleaningDone) "Done" else "Pending"} • Ready to rent: ${if (vacancy.readyForRent) "Yes" else "No"}"
                } else {
                    "खाली हुआ (${vacancy.previousTenant}) • जाँच: ${if (vacancy.moveOutInspectionDone) "पूर्ण" else "बाकी"} • सफ़ाई: ${if (vacancy.cleaningDone) "पूर्ण" else "बाकी"}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SlateInk
            )
            Text(
                text = "${if (language == AppLanguage.EN) "Damage Assessment" else "नुकसान जाँच"}: ${if (language == AppLanguage.EN) vacancy.damageAssessmentEn else vacancy.damageAssessmentHi}",
                style = MaterialTheme.typography.labelMedium,
                color = SlateInk
            )
            Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(
                        text = if (language == AppLanguage.EN) "Deposit & Outstanding Rent Settlement" else "डिपॉज़िट और बकाया हिसाब",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${formatInr(vacancy.totalDepositInr)} - ${formatInr(vacancy.deductionInr)} - ${formatInr(vacancy.outstandingRentInr)} = ${formatInr(refund)} refundable",
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmTeal
                    )
                }
            }
            vacancy.tenantLeads.forEach { lead ->
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Text("${lead.name} • ${lead.profession}", style = MaterialTheme.typography.labelLarge)
                        Text(if (language == AppLanguage.EN) lead.statusEn else lead.statusHi, style = MaterialTheme.typography.labelMedium, color = CalmTeal)
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerIssuesScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onApproveQuote: (String, Boolean) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    val quotes = state.quotes.filter { it.propertyId == prop.id }
    val issues = state.issues.filter { it.propertyId == prop.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        item {
            Text(
                text = if (lang == AppLanguage.EN) "Repair Quotations & Receipts" else "मरम्मत कोटेशन और रसीदें",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(quotes, key = { it.id }) { quote ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatInr(quote.actualExpenseInr ?: quote.quotedAmountInr),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val (bg, fg) = when (quote.approvalStatus) {
                            ApprovalStatus.PENDING -> StatusAttentionBg to StatusAttentionFg
                            ApprovalStatus.APPROVED, ApprovalStatus.AUTO_APPROVED -> StatusGoodBg to StatusGoodFg
                            ApprovalStatus.REJECTED -> StatusUrgentBg to StatusUrgentFg
                        }
                        StatusPill(AppStrings.approvalStatus(quote.approvalStatus, lang), bg, fg)
                    }
                    Text(if (lang == AppLanguage.EN) quote.problemDescriptionEn else quote.problemDescriptionHi, style = MaterialTheme.typography.titleMedium)
                    Text(if (lang == AppLanguage.EN) quote.proposedRepairEn else quote.proposedRepairHi, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${quote.contractorDetails} • ETA: ${quote.estimatedCompletionDate}" + (quote.receiptNumber?.let { " • Receipt #$it" } ?: ""),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                    quote.completionNotes?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = StatusGoodFg)
                    }
                    if (quote.beforePhoto != null || quote.afterPhoto != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            quote.beforePhoto?.let { ProofPhotoThumbnail(it, lang) }
                            quote.afterPhoto?.let { ProofPhotoThumbnail(it, lang) }
                        }
                    }
                    if (quote.approvalStatus == ApprovalStatus.PENDING) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onApproveQuote(quote.id, false) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text(AppStrings.reject.get(lang)) }
                            Button(
                                onClick = { onApproveQuote(quote.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGoodFg),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text(AppStrings.approve.get(lang)) }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (lang == AppLanguage.EN) "Tenant Complaint Progress" else "किरायेदार शिकायत प्रगति",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        if (issues.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusGoodBg)
                ) {
                    Text(
                        text = if (lang == AppLanguage.EN) "No open issues for this property." else "इस प्रॉपर्टी में कोई खुली समस्या नहीं है।",
                        style = MaterialTheme.typography.bodyLarge,
                        color = StatusGoodFg,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(issues, key = { it.id }) { issue -> IssueDetailCard(issue, lang) }
        }
    }
}

@Composable
fun IssueDetailCard(issue: PropertyIssue, language: AppLanguage) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = AppStrings.issueCategory(issue.category, language),
                    bgColor = MaterialTheme.colorScheme.surfaceVariant,
                    fgColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(issue.reportedAt, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            }
            Text(if (language == AppLanguage.EN) issue.titleEn else issue.titleHi, style = MaterialTheme.typography.titleMedium)
            Text(issue.description, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
            IssueProgressStepper(currentStatus = issue.status, language = language)
            Text(
                text = if (language == AppLanguage.EN) issue.repairCommentEn else issue.repairCommentHi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (issue.photo != null || issue.afterPhoto != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    issue.photo?.let { ProofPhotoThumbnail(it, language) }
                    issue.afterPhoto?.let { ProofPhotoThumbnail(it, language) }
                }
            }
        }
    }
}

@Composable
fun OwnerMoneyScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onMarkPlanPaid: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    val entries = state.ledger.filter { it.propertyId == prop.id }
    val income = entries.filter { it.type == LedgerType.RENT_INCOME }.sumOf { it.amountInr }
    val propertyExpenses = entries.filter {
        it.type != LedgerType.RENT_INCOME && it.type != LedgerType.CARETAKER_SERVICE_FEE
    }.sumOf { it.amountInr }
    val serviceFees = entries.filter { it.type == LedgerType.CARETAKER_SERVICE_FEE }.sumOf { it.amountInr }
    val netProperty = income - propertyExpenses
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.monthlyStatement.get(lang), style = MaterialTheme.typography.titleLarge)
                    MoneyRow(if (lang == AppLanguage.EN) "Rent Received" else "प्राप्त किराया", formatInr(income), StatusGoodFg)
                    MoneyRow(if (lang == AppLanguage.EN) "Property Expenses" else "प्रॉपर्टी खर्च", "- ${formatInr(propertyExpenses)}", StatusAttentionFg)
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (lang == AppLanguage.EN) "Net Property Balance" else "शुद्ध प्रॉपर्टी बैलेंस", style = MaterialTheme.typography.titleMedium)
                        Text(formatInr(netProperty), style = MaterialTheme.typography.headlineSmall, color = CalmTeal)
                    }
                    Surface(color = SlateMist, shape = RoundedCornerShape(10.dp)) {
                        MoneyRow(
                            label = if (lang == AppLanguage.EN) "Caretaker Fee (Separate)" else "केयरटेकर शुल्क (अलग)",
                            value = formatInr(serviceFees),
                            valueColor = SlateInk,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val res = PdfExporter.generateAndShareCaCsv(context, prop, entries, lang)
                                onShowMessage(res.getOrElse { it.message ?: "CSV error" })
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp).testTag("export_ca_csv_button")
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppStrings.exportCaCsv.get(lang), maxLines = 1)
                        }
                        Button(
                            onClick = {
                                val res = PdfExporter.generateAndShareCaStatementPdf(context, prop, entries, lang)
                                onShowMessage(res.getOrElse { it.message ?: "PDF error" })
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp).testTag("export_ca_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(AppStrings.exportCaPdf.get(lang), maxLines = 1)
                        }
                    }
                }
            }
        }

        // Service Plan Card (No real payment processing — simulated status only)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppStrings.servicePlanTitle.get(lang), style = MaterialTheme.typography.labelLarge, color = CalmTeal)
                        Text(if (lang == AppLanguage.EN) prop.servicePlan.planNameEn else prop.servicePlan.planNameHi, style = MaterialTheme.typography.titleMedium)
                        Text("${formatInr(prop.servicePlan.monthlyFeeInr)}/mo • Renewal: ${prop.servicePlan.renewalDate}", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    }
                    if (!prop.servicePlan.isPaidThisMonth) {
                        Button(onClick = { onMarkPlanPaid(prop.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text(if (lang == AppLanguage.EN) "Record Fee" else "शुल्क दर्ज")
                        }
                    } else {
                        StatusPill(if (lang == AppLanguage.EN) "Paid" else "भुगतान हुआ", StatusGoodBg, StatusGoodFg)
                    }
                }
            }
        }

        item {
            Text(
                text = if (lang == AppLanguage.EN) "Audit-Locked Ledger Entries" else "ऑडिट-लॉक लेन-देन",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(entries, key = { it.id }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (lang == AppLanguage.EN) item.titleEn else item.titleHi, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${item.dateLabel} • Ref: ${item.paymentReference ?: item.receiptCode ?: "-"} • 🔒 Audit Locked",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                    Text(
                        text = (if (item.type == LedgerType.RENT_INCOME) "+ " else "- ") + formatInr(item.amountInr),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.type == LedgerType.RENT_INCOME) StatusGoodFg else InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MoneyRow(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = InkSecondary)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun OwnerDocsAndAlertsScreen(
    state: ZcaretakerUiState,
    onSelectProperty: (String) -> Unit,
    onToggleDocReminder: (String) -> Unit,
    onMarkDocPaid: (String) -> Unit,
    onAttachDocument: (String, String) -> Unit,
    onAddFamily: (String, String, String, Boolean) -> Unit,
    onToggleFamilyRepair: (String) -> Unit,
    onRemoveFamily: (String) -> Unit,
    onUpdateChannels: (Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    val lang = state.language
    val prop = state.selectedProperty
    val docs = state.docs.filter { it.propertyId == prop.id }
    val timeline = state.timeline.filter { it.propertyId == prop.id }
    var showAddFamilyDialog by remember { mutableStateOf(false) }
    var pendingDocAttachId by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val id = pendingDocAttachId
        if (uri != null && id != null) {
            onAttachDocument(id, uri.toString())
        }
        pendingDocAttachId = null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PropertySelectorStrip(state.properties, prop.id, lang, onSelectProperty) }

        item {
            Text(
                text = if (lang == AppLanguage.EN) "Documents & Deadlines" else "दस्तावेज़ और अंतिम तिथियाँ",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(docs, key = { it.id }) { doc ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (lang == AppLanguage.EN) doc.titleEn else doc.titleHi, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Issued: ${doc.issueDate} • Due/Exp: ${doc.expiryOrDueDate} • Renew: ${doc.renewalDate}",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Text(
                                text = "🔔 ${doc.reminderSchedule}" + (doc.amountInr?.let { " • ${formatInr(it)}" } ?: ""),
                                style = MaterialTheme.typography.labelMedium,
                                color = CalmTeal
                            )
                        }
                        Switch(checked = doc.reminderEnabled, onCheckedChange = { onToggleDocReminder(doc.id) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = if (doc.isPaidOrActive) {
                                if (lang == AppLanguage.EN) "Active / Paid" else "सक्रिय / भुगतान"
                            } else {
                                if (lang == AppLanguage.EN) "Due Soon" else "जल्द देय"
                            },
                            bgColor = if (doc.isPaidOrActive) StatusGoodBg else StatusAttentionBg,
                            fgColor = if (doc.isPaidOrActive) StatusGoodFg else StatusAttentionFg
                        )
                        if (!doc.isPaidOrActive) {
                            TextButton(onClick = { onMarkDocPaid(doc.id) }) {
                                Text(if (lang == AppLanguage.EN) "Mark Paid" else "भुगतान दर्ज")
                            }
                        }
                        TextButton(onClick = {
                            pendingDocAttachId = doc.id
                            docPicker.launch(arrayOf("application/pdf", "image/*"))
                        }) {
                            Text(
                                text = if (doc.attachedUri != null) {
                                    if (lang == AppLanguage.EN) "File Attached ✓" else "फ़ाइल जुड़ी ✓"
                                } else {
                                    if (lang == AppLanguage.EN) "Upload PDF/Img" else "फ़ाइल जोड़ें"
                                }
                            )
                        }
                    }
                }
            }
        }

        // Chronological Trust & Accountability Timeline
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CalmTeal)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.timelineTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                    }
                    timeline.take(6).forEach { act ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("${act.timestamp} • ${act.responsibleUser}", style = MaterialTheme.typography.labelMedium, color = CalmTeal)
                                Text(if (lang == AppLanguage.EN) act.summaryEn else act.summaryHi, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Family Access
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
                        Text(AppStrings.familyAccessTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                        FilledTonalButton(onClick = { showAddFamilyDialog = true }, modifier = Modifier.defaultMinSize(minHeight = 44.dp)) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.EN) "Invite" else "जोड़ें")
                        }
                    }
                    state.familyMembers.forEach { member ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.name, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = "${if (lang == AppLanguage.EN) member.relationEn else member.relationHi} • ${member.contact}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkSecondary
                                        )
                                    }
                                    IconButton(onClick = { onRemoveFamily(member.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove family member")
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusPill(
                                        text = if (member.canViewDocuments) "Docs: View-Only" else "No Docs",
                                        bgColor = SoftSageMist,
                                        fgColor = DeepSageInk
                                    )
                                    FilterChip(
                                        selected = member.canApproveRepairs,
                                        onClick = { onToggleFamilyRepair(member.id) },
                                        label = {
                                            Text(if (member.canApproveRepairs) "Can Approve Repairs" else "View-Only (No Approve)")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Simulated Notifications Preferences + Log
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.alertsTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.channels.whatsapp,
                            onClick = { onUpdateChannels(!state.channels.whatsapp, state.channels.sms, state.channels.email, state.channels.inApp) },
                            label = { Text("WhatsApp") }
                        )
                        FilterChip(
                            selected = state.channels.sms,
                            onClick = { onUpdateChannels(state.channels.whatsapp, !state.channels.sms, state.channels.email, state.channels.inApp) },
                            label = { Text("SMS") }
                        )
                        FilterChip(
                            selected = state.channels.email,
                            onClick = { onUpdateChannels(state.channels.whatsapp, state.channels.sms, !state.channels.email, state.channels.inApp) },
                            label = { Text("Email") }
                        )
                        FilterChip(
                            selected = state.channels.inApp,
                            onClick = { onUpdateChannels(state.channels.whatsapp, state.channels.sms, state.channels.email, !state.channels.inApp) },
                            label = { Text("In-App") }
                        )
                    }
                    state.notifications.take(4).forEach { n ->
                        Surface(color = SoftSageMist.copy(alpha = 0.45f), shape = RoundedCornerShape(10.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("${n.channel} • ${n.timestamp}", style = MaterialTheme.typography.labelMedium, color = DeepSageInk)
                                Text(if (lang == AppLanguage.EN) n.messageEn else n.messageHi, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddFamilyDialog) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var canViewDocs by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showAddFamilyDialog = false },
            title = { Text(AppStrings.addFamilyMember.get(lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relation") }, singleLine = true)
                    OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("WhatsApp / Email") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = canViewDocs, onCheckedChange = { canViewDocs = it })
                        Text(if (lang == AppLanguage.EN) "Authorise document viewing" else "दस्तावेज़ देखने की अनुमति")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddFamily(name, relation, contact, canViewDocs)
                    showAddFamilyDialog = false
                }) { Text(if (lang == AppLanguage.EN) "Invite" else "जोड़ें") }
            },
            dismissButton = {
                TextButton(onClick = { showAddFamilyDialog = false }) { Text(AppStrings.cancel.get(lang)) }
            }
        )
    }
}
