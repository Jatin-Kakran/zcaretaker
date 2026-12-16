package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.UserRole
import com.example.ui.AppStrings
import com.example.ui.components.EmergencyAlertDialog
import com.example.ui.components.ZcaretakerTopHeader
import com.example.ui.screens.*
import com.example.ui.theme.ZcaretakerTheme
import com.example.viewmodel.ZcaretakerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZcaretakerTheme {
                ZCaretakerApp()
            }
        }
    }
}

@Composable
fun ZCaretakerApp(
    viewModel: ZcaretakerViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = state.language
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var ownerTab by remember { mutableIntStateOf(0) }
    var caretakerTab by remember { mutableIntStateOf(0) }
    var showEmergencyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ZcaretakerTopHeader(
                language = lang,
                activeRole = state.activeRole,
                lowDataMode = state.lowDataMode,
                emergencyBanner = state.activeEmergencyBanner,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onToggleLowData = { viewModel.toggleLowDataMode() },
                onSwitchRole = { viewModel.switchRole(it) },
                onOpenEmergency = { showEmergencyDialog = true },
                onDismissEmergencyBanner = { viewModel.dismissEmergencyBanner() }
            )
        },
        bottomBar = {
            when (state.activeRole) {
                UserRole.OWNER -> {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        NavigationBarItem(
                            selected = ownerTab == 0,
                            onClick = { ownerTab = 0 },
                            icon = { Icon(if (ownerTab == 0) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = null) },
                            label = { Text(AppStrings.navHome.get(lang)) },
                            modifier = Modifier.testTag("owner_nav_home")
                        )
                        NavigationBarItem(
                            selected = ownerTab == 1,
                            onClick = { ownerTab = 1 },
                            icon = { Icon(if (ownerTab == 1) Icons.Filled.Build else Icons.Outlined.Build, contentDescription = null) },
                            label = { Text(AppStrings.navIssues.get(lang)) },
                            modifier = Modifier.testTag("owner_nav_issues")
                        )
                        NavigationBarItem(
                            selected = ownerTab == 2,
                            onClick = { ownerTab = 2 },
                            icon = { Icon(if (ownerTab == 2) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet, contentDescription = null) },
                            label = { Text(AppStrings.navMoney.get(lang)) },
                            modifier = Modifier.testTag("owner_nav_money")
                        )
                        NavigationBarItem(
                            selected = ownerTab == 3,
                            onClick = { ownerTab = 3 },
                            icon = { Icon(if (ownerTab == 3) Icons.Filled.VerifiedUser else Icons.Outlined.VerifiedUser, contentDescription = null) },
                            label = { Text(AppStrings.navDocs.get(lang)) },
                            modifier = Modifier.testTag("owner_nav_docs")
                        )
                    }
                }
                UserRole.CARETAKER -> {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        NavigationBarItem(
                            selected = caretakerTab == 0,
                            onClick = { caretakerTab = 0 },
                            icon = { Icon(if (caretakerTab == 0) Icons.Filled.FactCheck else Icons.Outlined.FactCheck, contentDescription = null) },
                            label = { Text(AppStrings.navVisits.get(lang)) },
                            modifier = Modifier.testTag("caretaker_nav_visits")
                        )
                        NavigationBarItem(
                            selected = caretakerTab == 1,
                            onClick = { caretakerTab = 1 },
                            icon = { Icon(if (caretakerTab == 1) Icons.Filled.Handyman else Icons.Outlined.Handyman, contentDescription = null) },
                            label = { Text(AppStrings.navRepairs.get(lang)) },
                            modifier = Modifier.testTag("caretaker_nav_repairs")
                        )
                        NavigationBarItem(
                            selected = caretakerTab == 2,
                            onClick = { caretakerTab = 2 },
                            icon = { Icon(if (caretakerTab == 2) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong, contentDescription = null) },
                            label = { Text(AppStrings.navLedger.get(lang)) },
                            modifier = Modifier.testTag("caretaker_nav_accounts")
                        )
                    }
                }
                UserRole.RENTER -> {
                    Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                when (state.activeRole) {
                    UserRole.OWNER -> {
                        when (ownerTab) {
                            0 -> OwnerHomeScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onApproveQuote = { id, ok -> viewModel.approveOrRejectQuote(id, ok) },
                                onUpdateAutoLimit = { id, limit -> viewModel.updateAutoApproveLimit(id, limit) },
                                onJumpToIssues = { ownerTab = 1 },
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                            1 -> OwnerIssuesScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onApproveQuote = { id, ok -> viewModel.approveOrRejectQuote(id, ok) }
                            )
                            2 -> OwnerMoneyScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onMarkPlanPaid = { viewModel.markServicePlanPaid(it) },
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                            )
                            else -> OwnerDocsAndAlertsScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onToggleDocReminder = { viewModel.toggleDocReminder(it) },
                                onMarkDocPaid = { viewModel.markDocPaid(it) },
                                onAttachDocument = { id, uri -> viewModel.attachDocumentFile(id, uri) },
                                onAddFamily = { n, r, c, docs -> viewModel.addFamilyMember(n, r, c, docs) },
                                onToggleFamilyRepair = { viewModel.toggleFamilyRepairPermission(it) },
                                onRemoveFamily = { viewModel.removeFamilyMember(it) },
                                onUpdateChannels = { w, s, e, i -> viewModel.updateChannels(w, s, e, i) }
                            )
                        }
                    }
                    UserRole.CARETAKER -> {
                        when (caretakerTab) {
                            0 -> CaretakerVisitsScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onSubmitInspection = { id, list, obs, rec, rem, gps, vid, uri ->
                                    viewModel.submitMonthlyInspection(id, list, obs, rec, rem, gps, vid, uri)
                                }
                            )
                            1 -> CaretakerRepairsScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onAdvanceIssue = { id, comment -> viewModel.advanceIssueStatus(id, comment) },
                                onSubmitQuote = { pid, prob, propRep, contr, amt, eta, uri ->
                                    viewModel.submitRepairQuote(pid, prob, propRep, contr, amt, eta, uri)
                                },
                                onCompleteRepair = { qid, amt, rec, notes, uri ->
                                    viewModel.completeRepairWithReceipt(qid, amt, rec, notes, uri)
                                }
                            )
                            else -> CaretakerMoneyVacancyScreen(
                                state = state,
                                onSelectProperty = { viewModel.selectProperty(it) },
                                onAddLedgerEntry = { pid, t, type, amt, ref ->
                                    viewModel.addLedgerEntry(pid, t, type, amt, ref)
                                },
                                onAddAuditCorrection = { id, reason, delta ->
                                    viewModel.addAuditCorrection(id, reason, delta)
                                },
                                onToggleVacancy = { viewModel.toggleVacancyMode(it) },
                                onUpdateVacancyChecklist = { pid, clean, ready ->
                                    viewModel.updateVacancyChecklist(pid, clean, ready)
                                },
                                onAddTenantLead = { pid, n, prof -> viewModel.addTenantLead(pid, n, prof) },
                                onOnboardNewTenant = { pid, name, phone, rent ->
                                    viewModel.onboardNewTenant(pid, name, phone, rent)
                                },
                                onSelectPlan = { pid, opt -> viewModel.selectServicePlan(pid, opt) },
                                onMarkPlanPaid = { viewModel.markServicePlanPaid(it) }
                            )
                        }
                    }
                    UserRole.RENTER -> {
                        RenterScreen(
                            state = state,
                            onSelectProperty = { viewModel.selectProperty(it) },
                            onReportIssue = { pid, cat, desc, uri ->
                                viewModel.reportRenterIssue(pid, cat, desc, uri)
                            },
                            onOpenEmergency = { showEmergencyDialog = true },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                    }
                }
            }
        }
    }

    if (showEmergencyDialog) {
        EmergencyAlertDialog(
            property = state.selectedProperty,
            language = lang,
            onDismiss = { showEmergencyDialog = false },
            onTrigger = { type, note ->
                viewModel.triggerEmergency(state.selectedProperty.id, type, note)
                showEmergencyDialog = false
            }
        )
    }
}
