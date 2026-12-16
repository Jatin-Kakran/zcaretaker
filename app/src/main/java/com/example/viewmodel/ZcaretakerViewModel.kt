package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.R
import com.example.data.SampleData
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ZcaretakerUiState(
    val language: AppLanguage = AppLanguage.EN,
    val activeRole: UserRole = UserRole.OWNER,
    val selectedPropertyId: String = "prop_sunrise",
    val lowDataMode: Boolean = true,
    val properties: List<Property> = SampleData.initialProperties(),
    val issues: List<PropertyIssue> = SampleData.initialIssues(),
    val quotes: List<RepairQuote> = SampleData.initialQuotes(),
    val ledger: List<LedgerEntry> = SampleData.initialLedger(),
    val docs: List<DocumentDeadline> = SampleData.initialDocs(),
    val familyMembers: List<FamilyMember> = SampleData.initialFamily(),
    val availablePlans: List<ServicePlanOption> = SampleData.availablePlans(),
    val channels: NotificationChannels = NotificationChannels(),
    val notifications: List<NotificationLogItem> = SampleData.initialNotifications(),
    val timeline: List<ActivityRecord> = SampleData.initialTimeline(),
    val activeEmergencyBanner: String? = null,
    val feedbackMessage: String? = null
) {
    val selectedProperty: Property
        get() = properties.firstOrNull { it.id == selectedPropertyId } ?: properties.first()
}

class ZcaretakerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ZcaretakerUiState())
    val uiState: StateFlow<ZcaretakerUiState> = _uiState.asStateFlow()

    private fun currentTimeStampIst(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH)
        return "${sdf.format(Date())} IST"
    }

    private fun currentShortTime(): String {
        val sdf = SimpleDateFormat("dd MMM • hh:mm a", Locale.ENGLISH)
        return "${sdf.format(Date())} IST"
    }

    fun toggleLanguage() {
        _uiState.update { state ->
            state.copy(language = if (state.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN)
        }
    }

    fun switchRole(role: UserRole) {
        _uiState.update { state ->
            val nextPropId = if (role == UserRole.RENTER && state.selectedProperty.renterName == null) {
                state.properties.firstOrNull { it.renterName != null }?.id ?: state.selectedPropertyId
            } else {
                state.selectedPropertyId
            }
            state.copy(activeRole = role, selectedPropertyId = nextPropId)
        }
    }

    fun selectProperty(propertyId: String) {
        _uiState.update { it.copy(selectedPropertyId = propertyId) }
    }

    fun toggleLowDataMode() {
        _uiState.update { state ->
            val next = !state.lowDataMode
            val msg = if (state.language == AppLanguage.EN) {
                if (next) "Low-data mode ON: photos compressed (~88 KB)" else "Standard sync mode ON"
            } else {
                if (next) "कम डेटा मोड चालू (~88 KB)" else "सामान्य सिंक चालू"
            }
            state.copy(lowDataMode = next, feedbackMessage = msg)
        }
    }

    fun showFeedback(msg: String) {
        _uiState.update { it.copy(feedbackMessage = msg) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun dismissEmergencyBanner() {
        _uiState.update { it.copy(activeEmergencyBanner = null) }
    }

    fun updateAutoApproveLimit(propertyId: String, limitInr: Int) {
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: return@update state
            val updated = state.properties.map {
                if (it.id == propertyId) it.copy(autoApproveLimitInr = limitInr) else it
            }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.ownerName} (Owner)",
                actionType = "POLICY_UPDATED",
                summaryEn = "Set pre-approved repair spending limit to ₹$limitInr.",
                summaryHi = "ऑटो-मंज़ूरी मरम्मत सीमा ₹$limitInr तय की।"
            )
            state.copy(
                properties = updated,
                timeline = listOf(act) + state.timeline,
                feedbackMessage = if (state.language == AppLanguage.EN) "Auto-approve limit set to ₹$limitInr" else "ऑटो-मंज़ूरी सीमा ₹$limitInr तय की गई"
            )
        }
    }

    fun approveOrRejectQuote(quoteId: String, approve: Boolean) {
        _uiState.update { state ->
            val quote = state.quotes.firstOrNull { it.id == quoteId } ?: return@update state
            val prop = state.properties.firstOrNull { it.id == quote.propertyId } ?: state.selectedProperty
            val newStatus = if (approve) ApprovalStatus.APPROVED else ApprovalStatus.REJECTED
            val updatedQuotes = state.quotes.map {
                if (it.id == quoteId) it.copy(approvalStatus = newStatus) else it
            }

            val updatedIssues = if (approve && quote.issueId != null) {
                state.issues.map { iss ->
                    if (iss.id == quote.issueId && iss.status != IssueStatus.DONE) {
                        iss.copy(
                            status = IssueStatus.FIXING,
                            repairCommentEn = "Owner approved ₹${quote.quotedAmountInr}. Contractor ${quote.contractorDetails} assigned.",
                            repairCommentHi = "मालिक ने ₹${quote.quotedAmountInr} मंज़ूर किए। काम शुरू हो गया है।"
                        )
                    } else iss
                }
            } else state.issues

            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = quote.propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.ownerName} (Owner)",
                actionType = if (approve) "QUOTE_APPROVED" else "QUOTE_REJECTED",
                summaryEn = "${if (approve) "Approved" else "Rejected"} ₹${quote.quotedAmountInr} quotation for ${quote.problemDescriptionEn}.",
                summaryHi = "${quote.problemDescriptionHi} का ₹${quote.quotedAmountInr} कोटेशन ${if (approve) "मंज़ूर" else "अस्वीकार"} किया।"
            )
            val notif = NotificationLogItem(
                id = "n_${System.currentTimeMillis()}",
                timestamp = currentShortTime(),
                channel = simulatedChannelLabel(state.channels),
                recipient = "${prop.caretakerName} (Caretaker)",
                messageEn = "Owner ${if (approve) "APPROVED" else "REJECTED"} ₹${quote.quotedAmountInr} for ${quote.problemDescriptionEn}.",
                messageHi = "मालिक ने ${quote.problemDescriptionHi} (₹${quote.quotedAmountInr}) ${if (approve) "मंज़ूर" else "अस्वीकार"} किया।"
            )
            state.copy(
                quotes = updatedQuotes,
                issues = updatedIssues,
                timeline = listOf(act) + state.timeline,
                notifications = listOf(notif) + state.notifications,
                feedbackMessage = if (state.language == AppLanguage.EN) {
                    if (approve) "Approved ₹${quote.quotedAmountInr} (Simulated alert logged)" else "Quotation rejected"
                } else {
                    if (approve) "₹${quote.quotedAmountInr} मंज़ूर (सिमुलेटेड अलर्ट लॉग)" else "कोटेशन अस्वीकृत"
                }
            )
        }
    }

    fun reportRenterIssue(
        propertyId: String,
        category: IssueCategory,
        description: String,
        pickedPhotoUri: String?
    ) {
        if (description.isBlank()) return
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: state.selectedProperty
            val renter = "${prop.renterName ?: "Renter"} (Renter)"
            val newIssue = PropertyIssue(
                id = "iss_${System.currentTimeMillis()}",
                propertyId = prop.id,
                titleEn = description.trim(),
                titleHi = description.trim(),
                description = description.trim(),
                category = category,
                status = IssueStatus.REPORTED,
                reportedBy = renter,
                reportedAt = "Today",
                photo = if (pickedPhotoUri != null) {
                    PhotoProof(
                        id = "p_${System.currentTimeMillis()}",
                        labelEn = "Renter uploaded photo",
                        labelHi = "किरायेदार की फ़ोटो",
                        pickedUri = pickedPhotoUri,
                        compressedSizeKb = if (state.lowDataMode) 86 else 640
                    )
                } else {
                    PhotoProof(
                        id = "p_${System.currentTimeMillis()}",
                        labelEn = "Demo photo attachment",
                        labelHi = "डेमो फ़ोटो",
                        drawableRes = R.drawable.img_issue_leak_1796493197041,
                        compressedSizeKb = 88
                    )
                },
                repairCommentEn = "Reported via property link. Caretaker & Owner notified (simulated).",
                repairCommentHi = "प्रॉपर्टी लिंक से रिपोर्ट हुआ। केयरटेकर और मालिक को सूचना लॉग हुई।"
            )
            val updatedProps = state.properties.map {
                if (it.id == prop.id && it.status == PropertyStatus.GOOD) {
                    it.copy(status = PropertyStatus.NEEDS_ATTENTION)
                } else it
            }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = prop.id,
                timestamp = currentTimeStampIst(),
                responsibleUser = renter,
                actionType = "ISSUE_REPORTED",
                summaryEn = "Reported ${category.name.lowercase().replace('_', ' ')} issue: \"$description\".",
                summaryHi = "नई समस्या रिपोर्ट की: \"$description\"।"
            )
            val notif = NotificationLogItem(
                id = "n_${System.currentTimeMillis()}",
                timestamp = currentShortTime(),
                channel = simulatedChannelLabel(state.channels),
                recipient = "${prop.caretakerName} & ${prop.ownerName}",
                messageEn = "${prop.nameEn}: New renter issue reported — \"$description\".",
                messageHi = "${prop.nameHi}: किरायेदार ने नई समस्या भेजी — \"$description\"।"
            )
            state.copy(
                properties = updatedProps,
                issues = listOf(newIssue) + state.issues,
                timeline = listOf(act) + state.timeline,
                notifications = listOf(notif) + state.notifications,
                feedbackMessage = if (state.language == AppLanguage.EN) {
                    "Submitted! Track progress below."
                } else {
                    "समस्या दर्ज हो गई! नीचे स्थिति देखें।"
                }
            )
        }
    }

    fun advanceIssueStatus(issueId: String, comment: String = "") {
        _uiState.update { state ->
            val issue = state.issues.firstOrNull { it.id == issueId } ?: return@update state
            val prop = state.properties.firstOrNull { it.id == issue.propertyId } ?: state.selectedProperty
            val nextStatus = when (issue.status) {
                IssueStatus.REPORTED -> IssueStatus.SEEN
                IssueStatus.SEEN -> IssueStatus.FIXING
                IssueStatus.FIXING -> IssueStatus.DONE
                IssueStatus.DONE -> IssueStatus.DONE
            }
            val noteEn = comment.ifBlank {
                when (nextStatus) {
                    IssueStatus.SEEN -> "Caretaker ${prop.caretakerName} reviewed the problem."
                    IssueStatus.FIXING -> "Contractor on site — repair in progress."
                    IssueStatus.DONE -> "Repair completed and verified."
                    IssueStatus.REPORTED -> issue.repairCommentEn
                }
            }
            val noteHi = comment.ifBlank {
                when (nextStatus) {
                    IssueStatus.SEEN -> "केयरटेकर ${prop.caretakerName} ने समस्या देख ली है।"
                    IssueStatus.FIXING -> "मिस्त्री काम कर रहा है।"
                    IssueStatus.DONE -> "मरम्मत पूरी हो गई है।"
                    IssueStatus.REPORTED -> issue.repairCommentHi
                }
            }
            val updatedIssues = state.issues.map {
                if (it.id == issueId) {
                    it.copy(
                        status = nextStatus,
                        repairCommentEn = noteEn,
                        repairCommentHi = noteHi,
                        afterPhoto = if (nextStatus == IssueStatus.DONE && it.afterPhoto == null) {
                            PhotoProof("after_${it.id}", "After repair", "मरम्मत के बाद", drawableRes = R.drawable.img_inspection_clean_1796493198132)
                        } else it.afterPhoto
                    )
                } else it
            }
            // If all issues on this property are now DONE and no urgent checklist items, restore Good status
            val remainingOpen = updatedIssues.any { it.propertyId == prop.id && it.status != IssueStatus.DONE }
            val updatedProps = state.properties.map {
                if (it.id == prop.id && !remainingOpen && it.status == PropertyStatus.NEEDS_ATTENTION) {
                    it.copy(status = PropertyStatus.GOOD)
                } else it
            }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = prop.id,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "ISSUE_STATUS",
                summaryEn = "Updated \"${issue.titleEn}\" to ${nextStatus.name}.",
                summaryHi = "\"${issue.titleHi}\" की स्थिति ${nextStatus.name} की।"
            )
            val notif = NotificationLogItem(
                id = "n_${System.currentTimeMillis()}",
                timestamp = currentShortTime(),
                channel = simulatedChannelLabel(state.channels),
                recipient = "Renter & Owner",
                messageEn = "${prop.nameEn}: Issue \"${issue.titleEn}\" is now ${nextStatus.name}.",
                messageHi = "${prop.nameHi}: समस्या \"${issue.titleHi}\" की स्थिति अब ${nextStatus.name} है।"
            )
            state.copy(
                properties = updatedProps,
                issues = updatedIssues,
                timeline = listOf(act) + state.timeline,
                notifications = listOf(notif) + state.notifications,
                feedbackMessage = if (state.language == AppLanguage.EN) "Updated to ${nextStatus.name}" else "स्थिति बदली: ${nextStatus.name}"
            )
        }
    }

    fun submitRepairQuote(
        propertyId: String,
        problemDesc: String,
        proposedRepair: String,
        contractorDetails: String,
        amountInr: Int,
        etaDate: String,
        beforePhotoUri: String?
    ) {
        if (problemDesc.isBlank() || amountInr <= 0) return
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: state.selectedProperty
            val isAuto = prop.autoApproveLimitInr > 0 && amountInr <= prop.autoApproveLimitInr
            val status = if (isAuto) ApprovalStatus.AUTO_APPROVED else ApprovalStatus.PENDING
            val newQuote = RepairQuote(
                id = "q_${System.currentTimeMillis()}",
                propertyId = prop.id,
                issueId = null,
                problemDescriptionEn = problemDesc.trim(),
                problemDescriptionHi = problemDesc.trim(),
                proposedRepairEn = proposedRepair.ifBlank { problemDesc.trim() },
                proposedRepairHi = proposedRepair.ifBlank { problemDesc.trim() },
                contractorDetails = contractorDetails.ifBlank { "Local Verified Technician" },
                quotedAmountInr = amountInr,
                estimatedCompletionDate = etaDate.ifBlank { "Within 2 days" },
                approvalStatus = status,
                createdAt = "05 Dec 2026",
                beforePhoto = if (beforePhotoUri != null) {
                    PhotoProof("b_${System.currentTimeMillis()}", "Before photo", "पहले की फ़ोटो", pickedUri = beforePhotoUri)
                } else {
                    PhotoProof("b_${System.currentTimeMillis()}", "Supporting photo", "समस्या फ़ोटो", drawableRes = R.drawable.img_issue_leak_1796493197041)
                }
            )
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = prop.id,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "REPAIR_QUOTE",
                summaryEn = "Submitted ₹$amountInr quotation for \"$problemDesc\" (${status.name}).",
                summaryHi = "\"$problemDesc\" के लिए ₹$amountInr का कोटेशन भेजा (${status.name})।"
            )
            val notif = NotificationLogItem(
                id = "n_${System.currentTimeMillis()}",
                timestamp = currentShortTime(),
                channel = simulatedChannelLabel(state.channels),
                recipient = "${prop.ownerName} (Owner)",
                messageEn = if (isAuto) {
                    "${prop.nameEn}: Auto-approved ₹$amountInr repair (under ₹${prop.autoApproveLimitInr} policy)."
                } else {
                    "${prop.nameEn}: Approval requested for ₹$amountInr — \"$problemDesc\"."
                },
                messageHi = if (isAuto) {
                    "${prop.nameHi}: ₹$amountInr की मरम्मत ऑटो-मंज़ूर हुई।"
                } else {
                    "${prop.nameHi}: ₹$amountInr के लिए आपकी मंज़ूरी चाहिए।"
                }
            )
            state.copy(
                quotes = listOf(newQuote) + state.quotes,
                timeline = listOf(act) + state.timeline,
                notifications = listOf(notif) + state.notifications,
                feedbackMessage = if (state.language == AppLanguage.EN) {
                    if (isAuto) "Under ₹${prop.autoApproveLimitInr} policy — Auto-approved!" else "Quotation sent to Owner"
                } else {
                    if (isAuto) "₹${prop.autoApproveLimitInr} सीमा के अंदर — ऑटो-मंज़ूर!" else "मालिक को कोटेशन भेजा गया"
                }
            )
        }
    }

    fun completeRepairWithReceipt(
        quoteId: String,
        actualExpenseInr: Int,
        receiptNumber: String,
        completionNotes: String,
        afterPhotoUri: String?
    ) {
        _uiState.update { state ->
            val quote = state.quotes.firstOrNull { it.id == quoteId } ?: return@update state
            val prop = state.properties.firstOrNull { it.id == quote.propertyId } ?: state.selectedProperty
            val finalAmount = if (actualExpenseInr > 0) actualExpenseInr else quote.quotedAmountInr
            val finalReceipt = receiptNumber.ifBlank { "BILL-${(100..999).random()}" }

            val updatedQuotes = state.quotes.map { q ->
                if (q.id == quoteId) {
                    q.copy(
                        actualExpenseInr = finalAmount,
                        receiptNumber = finalReceipt,
                        completionNotes = completionNotes.ifBlank { "Completed cleanly and tested." },
                        afterPhoto = if (afterPhotoUri != null) {
                            PhotoProof("a_${q.id}", "After repair", "मरम्मत के बाद", pickedUri = afterPhotoUri)
                        } else {
                            PhotoProof("a_${q.id}", "After repair proof", "मरम्मत के बाद फ़ोटो", drawableRes = R.drawable.img_inspection_clean_1796493198132)
                        }
                    )
                } else q
            }
            val ledgerItem = LedgerEntry(
                id = "l_${System.currentTimeMillis()}",
                propertyId = quote.propertyId,
                dateLabel = "05 Dec 2026",
                titleEn = "${quote.problemDescriptionEn} (Repair)",
                titleHi = "${quote.problemDescriptionHi} (मरम्मत)",
                type = LedgerType.REPAIR_EXPENSE,
                amountInr = finalAmount,
                hasReceipt = true,
                receiptCode = finalReceipt
            )
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = quote.propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "REPAIR_COMPLETED",
                summaryEn = "Completed repair \"${quote.problemDescriptionEn}\" for ₹$finalAmount (Receipt $finalReceipt).",
                summaryHi = "\"${quote.problemDescriptionHi}\" मरम्मत ₹$finalAmount में पूरी (रसीद $finalReceipt)।"
            )
            val updatedIssues = if (quote.issueId != null) {
                state.issues.map { iss ->
                    if (iss.id == quote.issueId) {
                        iss.copy(
                            status = IssueStatus.DONE,
                            repairCommentEn = "Completed (₹$finalAmount, Receipt $finalReceipt).",
                            repairCommentHi = "पूर्ण हुआ (₹$finalAmount, रसीद $finalReceipt)।"
                        )
                    } else iss
                }
            } else state.issues

            state.copy(
                quotes = updatedQuotes,
                issues = updatedIssues,
                ledger = listOf(ledgerItem) + state.ledger,
                timeline = listOf(act) + state.timeline,
                feedbackMessage = if (state.language == AppLanguage.EN) "Final receipt & after-photo saved" else "अंतिम रसीद और फ़ोटो सेव हुई"
            )
        }
    }

    fun submitMonthlyInspection(
        propertyId: String,
        checklist: List<ChecklistItem>,
        observations: String,
        recommendations: String,
        remarks: String,
        gpsConsentGranted: Boolean,
        hasVideo: Boolean,
        pickedPhotoUri: String?
    ) {
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: state.selectedProperty
            val computedHealth = when {
                checklist.any { it.state == ChecklistState.URGENT } -> PropertyStatus.URGENT
                checklist.any { it.state == ChecklistState.NEEDS_ATTENTION } -> PropertyStatus.NEEDS_ATTENTION
                else -> PropertyStatus.GOOD
            }
            val urgentList = checklist.filter { it.state == ChecklistState.URGENT }.joinToString(", ") { it.titleEn }.ifBlank { "None" }
            val gpsText = if (gpsConsentGranted) {
                if (prop.id == "prop_sunrise") "28.5752° N, 77.3812° E (Simulated consent GPS)"
                else "28.6419° N, 77.3714° E (Simulated consent GPS)"
            } else {
                "Not recorded (GPS consent off)"
            }

            val photos = buildList {
                if (pickedPhotoUri != null) {
                    add(
                        PhotoProof(
                            id = "insp_p_${System.currentTimeMillis()}",
                            labelEn = "Inspection photo",
                            labelHi = "निरीक्षण फ़ोटो",
                            pickedUri = pickedPhotoUri,
                            compressedSizeKb = if (state.lowDataMode) 88 else 690
                        )
                    )
                }
                add(
                    PhotoProof(
                        id = "insp_clean_${System.currentTimeMillis()}",
                        labelEn = "Room condition photo",
                        labelHi = "कमरे की फ़ोटो",
                        drawableRes = R.drawable.img_inspection_clean_1796493198132,
                        compressedSizeKb = 84
                    )
                )
            }

            val newReport = InspectionReport(
                id = "insp_${System.currentTimeMillis()}",
                monthLabel = "December 2026",
                timestampLabel = currentTimeStampIst(),
                gpsConsentGranted = gpsConsentGranted,
                gpsLocation = gpsText,
                caretakerName = prop.caretakerName,
                overallCondition = computedHealth,
                observationsEn = observations.ifBlank {
                    "Checked all 9 categories. Overall property condition: ${computedHealth.name}."
                },
                observationsHi = observations.ifBlank {
                    "सभी 9 बिंदुओं की जाँच पूरी। प्रॉपर्टी की स्थिति: ${computedHealth.name}।"
                },
                recommendationsEn = recommendations.ifBlank { "Continue routine monthly maintenance." },
                recommendationsHi = recommendations.ifBlank { "नियमित मासिक देखभाल जारी रखें।" },
                urgentIssuesEn = urgentList,
                urgentIssuesHi = if (urgentList == "None") "कोई नहीं" else urgentList,
                caretakerRemarksEn = remarks.ifBlank { "Visit completed on schedule." },
                caretakerRemarksHi = remarks.ifBlank { "समय पर विज़िट पूरी हुई।" },
                checklist = checklist,
                photos = photos,
                hasWalkthroughVideo = hasVideo,
                videoDurationSec = 16
            )

            val updatedProps = state.properties.map {
                if (it.id == prop.id) {
                    it.copy(
                        latestInspection = newReport,
                        inspectionHistory = listOf(it.latestInspection) + it.inspectionHistory,
                        lastInspectionDate = "05 December 2026",
                        status = computedHealth
                    )
                } else it
            }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = prop.id,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "INSPECTION_SAVED",
                summaryEn = "Saved December inspection (${computedHealth.name}). Report locked in history.",
                summaryHi = "दिसंबर निरीक्षण (${computedHealth.name}) सेव और लॉक किया गया।"
            )
            val notif = NotificationLogItem(
                id = "n_${System.currentTimeMillis()}",
                timestamp = currentShortTime(),
                channel = simulatedChannelLabel(state.channels),
                recipient = "${prop.ownerName} & Family",
                messageEn = "${prop.nameEn}: 1-Minute Monthly Inspection Report ready (${computedHealth.name}).",
                messageHi = "${prop.nameHi}: 1-मिनट मासिक निरीक्षण रिपोर्ट तैयार है (${computedHealth.name})।"
            )
            state.copy(
                properties = updatedProps,
                timeline = listOf(act) + state.timeline,
                notifications = listOf(notif) + state.notifications,
                feedbackMessage = if (state.language == AppLanguage.EN) {
                    "Inspection saved to history & Owner notified!"
                } else {
                    "निरीक्षण इतिहास में सेव हुआ और मालिक को सूचना मिली!"
                }
            )
        }
    }

    fun addLedgerEntry(
        propertyId: String,
        title: String,
        type: LedgerType,
        amountInr: Int,
        referenceOrReceipt: String
    ) {
        if (title.isBlank() || amountInr <= 0) return
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: state.selectedProperty
            val code = referenceOrReceipt.ifBlank { "REF-${(100..999).random()}" }
            val entry = LedgerEntry(
                id = "l_${System.currentTimeMillis()}",
                propertyId = propertyId,
                dateLabel = "05 Dec 2026",
                titleEn = title.trim(),
                titleHi = title.trim(),
                type = type,
                amountInr = amountInr,
                paymentReference = if (type == LedgerType.RENT_INCOME) code else null,
                hasReceipt = true,
                receiptCode = code,
                isLockedAuditRecord = true
            )
            val updatedProps = if (type == LedgerType.RENT_INCOME) {
                state.properties.map {
                    if (it.id == propertyId) {
                        it.copy(rentStatus = RentStatus.RECEIVED, rentPaidDate = "05 Dec 2026", rentReference = code)
                    } else it
                }
            } else state.properties

            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = if (type == LedgerType.RENT_INCOME) "RENT_RECORDED" else "EXPENSE_LOGGED",
                summaryEn = "${if (type == LedgerType.RENT_INCOME) "Recorded rent" else "Logged expense"} ₹$amountInr ($title, Ref $code).",
                summaryHi = "${if (type == LedgerType.RENT_INCOME) "किराया" else "खर्च"} ₹$amountInr दर्ज किया ($title, Ref $code)।"
            )
            state.copy(
                properties = updatedProps,
                ledger = listOf(entry) + state.ledger,
                timeline = listOf(act) + state.timeline,
                feedbackMessage = if (state.language == AppLanguage.EN) "Locked audit entry saved" else "ऑडिट-लॉक प्रविष्टि सेव हुई"
            )
        }
    }

    fun addAuditCorrection(entryId: String, correctionReason: String, adjustedDeltaInr: Int) {
        if (correctionReason.isBlank() || adjustedDeltaInr == 0) return
        _uiState.update { state ->
            val orig = state.ledger.firstOrNull { it.id == entryId } ?: return@update state
            val prop = state.properties.firstOrNull { it.id == orig.propertyId } ?: state.selectedProperty
            val correctionEntry = LedgerEntry(
                id = "corr_${System.currentTimeMillis()}",
                propertyId = orig.propertyId,
                dateLabel = "05 Dec 2026",
                titleEn = "Audit Correction for ${orig.titleEn}: $correctionReason",
                titleHi = "${orig.titleHi} का ऑडिट सुधार: $correctionReason",
                type = orig.type,
                amountInr = adjustedDeltaInr,
                hasReceipt = true,
                receiptCode = "CORR-${orig.receiptCode ?: "LOG"}",
                isLockedAuditRecord = true,
                correctionNote = "Original record ${orig.id} preserved"
            )
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = orig.propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "AUDIT_CORRECTION",
                summaryEn = "Added audit correction (₹$adjustedDeltaInr) for ${orig.titleEn}; original record preserved.",
                summaryHi = "${orig.titleEn} के लिए ऑडिट सुधार जोड़ा गया; मूल रिकॉर्ड सुरक्षित है।"
            )
            state.copy(
                ledger = listOf(correctionEntry) + state.ledger,
                timeline = listOf(act) + state.timeline,
                feedbackMessage = if (state.language == AppLanguage.EN) "Audit correction logged (original preserved)" else "ऑडिट सुधार दर्ज (मूल रिकॉर्ड सुरक्षित)"
            )
        }
    }

    fun toggleDocReminder(docId: String) {
        _uiState.update { state ->
            state.copy(docs = state.docs.map { if (it.id == docId) it.copy(reminderEnabled = !it.reminderEnabled) else it })
        }
    }

    fun markDocPaid(docId: String) {
        _uiState.update { state ->
            val doc = state.docs.firstOrNull { it.id == docId } ?: return@update state
            val prop = state.properties.firstOrNull { it.id == doc.propertyId } ?: state.selectedProperty
            val updated = state.docs.map { if (it.id == docId) it.copy(isPaidOrActive = true) else it }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = doc.propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "DOCUMENT_UPDATED",
                summaryEn = "Marked \"${doc.titleEn}\" as Paid / Active.",
                summaryHi = "\"${doc.titleHi}\" भुगतान / सक्रिय दर्ज किया।"
            )
            state.copy(
                docs = updated,
                timeline = listOf(act) + state.timeline,
                feedbackMessage = if (state.language == AppLanguage.EN) "Document status updated" else "दस्तावेज़ स्थिति अपडेट हुई"
            )
        }
    }

    fun attachDocumentFile(docId: String, uri: String) {
        _uiState.update { state ->
            val updated = state.docs.map { if (it.id == docId) it.copy(attachedUri = uri) else it }
            state.copy(
                docs = updated,
                feedbackMessage = if (state.language == AppLanguage.EN) "Document file attached locally (prototype)" else "दस्तावेज़ फ़ाइल जोड़ी गई"
            )
        }
    }

    fun toggleVacancyMode(propertyId: String) {
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: return@update state
            val nowVacant = !prop.vacancy.isVacant
            val updated = state.properties.map { p ->
                if (p.id == propertyId) {
                    p.copy(
                        rentStatus = if (nowVacant) RentStatus.VACANT else RentStatus.PENDING,
                        vacancy = p.vacancy.copy(
                            isVacant = nowVacant,
                            previousTenant = p.vacancy.previousTenant.ifBlank { p.renterName ?: "Previous Tenant" },
                            moveOutDate = "05 Dec 2026",
                            totalDepositInr = if (p.vacancy.totalDepositInr == 0) p.monthlyRentInr * 2 else p.vacancy.totalDepositInr,
                            readyForRent = nowVacant && p.vacancy.cleaningDone
                        )
                    )
                } else p
            }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "VACANCY_MODE",
                summaryEn = if (nowVacant) "Enabled Vacancy & Move-Out mode." else "Marked property occupied.",
                summaryHi = if (nowVacant) "खाली घर और नया किरायेदार मोड चालू किया।" else "प्रॉपर्टी किराये पर चालू की।"
            )
            state.copy(properties = updated, timeline = listOf(act) + state.timeline)
        }
    }

    fun updateVacancyChecklist(propertyId: String, cleaningDone: Boolean, readyForRent: Boolean) {
        _uiState.update { state ->
            val updated = state.properties.map { p ->
                if (p.id == propertyId) {
                    p.copy(vacancy = p.vacancy.copy(cleaningDone = cleaningDone, readyForRent = readyForRent))
                } else p
            }
            state.copy(properties = updated)
        }
    }

    fun onboardNewTenant(propertyId: String, tenantName: String, phone: String, rentInr: Int) {
        if (tenantName.isBlank()) return
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: return@update state
            val finalRent = if (rentInr > 0) rentInr else prop.monthlyRentInr
            val updated = state.properties.map { p ->
                if (p.id == propertyId) {
                    p.copy(
                        renterName = tenantName.trim(),
                        renterPhone = phone.ifBlank { "+91 98000 11223" },
                        monthlyRentInr = finalRent,
                        rentStatus = RentStatus.RECEIVED,
                        rentPaidDate = "05 Dec 2026",
                        vacancy = p.vacancy.copy(isVacant = false, readyForRent = false)
                    )
                } else p
            }
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = propertyId,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${prop.caretakerName} (Caretaker)",
                actionType = "TENANT_ONBOARDED",
                summaryEn = "Onboarded new tenant $tenantName (₹$finalRent/mo). Previous property history kept intact.",
                summaryHi = "नए किरायेदार $tenantName को जोड़ा गया (₹$finalRent/माह)। पुराना इतिहास सुरक्षित है।"
            )
            state.copy(
                properties = updated,
                timeline = listOf(act) + state.timeline,
                feedbackMessage = if (state.language == AppLanguage.EN) "Tenant onboarded • History intact" else "नया किरायेदार जोड़ा गया • इतिहास सुरक्षित"
            )
        }
    }

    fun addTenantLead(propertyId: String, name: String, profession: String) {
        if (name.isBlank()) return
        _uiState.update { state ->
            val lead = TenantLead(
                id = "lead_${System.currentTimeMillis()}",
                name = name.trim(),
                profession = profession.ifBlank { "Working Professional" },
                statusEn = "Visit scheduled",
                statusHi = "विज़िट तय",
                visitDate = "10 Dec 2026"
            )
            val updated = state.properties.map { p ->
                if (p.id == propertyId) p.copy(vacancy = p.vacancy.copy(tenantLeads = listOf(lead) + p.vacancy.tenantLeads))
                else p
            }
            state.copy(
                properties = updated,
                feedbackMessage = if (state.language == AppLanguage.EN) "Tenant lead added" else "नया किरायेदार लीड जोड़ा गया"
            )
        }
    }

    fun addFamilyMember(name: String, relation: String, contact: String, canViewDocs: Boolean) {
        if (name.isBlank()) return
        _uiState.update { state ->
            val member = FamilyMember(
                id = "fam_${System.currentTimeMillis()}",
                name = name.trim(),
                relationEn = "${relation.ifBlank { "Relative" }} (View-Only)",
                relationHi = "${relation.ifBlank { "परिवार" }} (केवल देखने के लिए)",
                contact = contact.ifBlank { "+91 98000 00000" },
                canViewDocuments = canViewDocs,
                canApproveRepairs = false
            )
            state.copy(
                familyMembers = state.familyMembers + member,
                feedbackMessage = if (state.language == AppLanguage.EN) "Family view-only access added" else "परिवार को देखने का एक्सेस दिया गया"
            )
        }
    }

    fun toggleFamilyRepairPermission(memberId: String) {
        _uiState.update { state ->
            state.copy(
                familyMembers = state.familyMembers.map {
                    if (it.id == memberId) it.copy(canApproveRepairs = !it.canApproveRepairs) else it
                }
            )
        }
    }

    fun removeFamilyMember(memberId: String) {
        _uiState.update { state ->
            state.copy(familyMembers = state.familyMembers.filterNot { it.id == memberId })
        }
    }

    fun updateChannels(whatsapp: Boolean, sms: Boolean, email: Boolean, inApp: Boolean) {
        _uiState.update { state ->
            state.copy(channels = NotificationChannels(whatsapp, sms, email, inApp))
        }
    }

    fun selectServicePlan(propertyId: String, option: ServicePlanOption) {
        _uiState.update { state ->
            val updated = state.properties.map { p ->
                if (p.id == propertyId) {
                    p.copy(
                        servicePlan = p.servicePlan.copy(
                            planId = option.id,
                            planNameEn = option.nameEn,
                            planNameHi = option.nameHi,
                            monthlyFeeInr = option.monthlyFeeInr
                        )
                    )
                } else p
            }
            state.copy(
                properties = updated,
                feedbackMessage = if (state.language == AppLanguage.EN) "Plan updated to ${option.nameEn}" else "प्लान बदला गया: ${option.nameHi}"
            )
        }
    }

    fun markServicePlanPaid(propertyId: String) {
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: return@update state
            val updated = state.properties.map { p ->
                if (p.id == propertyId) {
                    p.copy(
                        servicePlan = p.servicePlan.copy(
                            isPaidThisMonth = true,
                            serviceHistory = listOf("Dec 2026: ₹${p.servicePlan.monthlyFeeInr} Paid") + p.servicePlan.serviceHistory
                        )
                    )
                } else p
            }
            val feeEntry = LedgerEntry(
                id = "l_${System.currentTimeMillis()}",
                propertyId = propertyId,
                dateLabel = "05 Dec 2026",
                titleEn = "${prop.servicePlan.planNameEn} Fee",
                titleHi = "${prop.servicePlan.planNameHi} शुल्क",
                type = LedgerType.CARETAKER_SERVICE_FEE,
                amountInr = prop.servicePlan.monthlyFeeInr,
                hasReceipt = true,
                receiptCode = "ZC-FEE-${(10..99).random()}"
            )
            state.copy(
                properties = updated,
                ledger = listOf(feeEntry) + state.ledger,
                feedbackMessage = if (state.language == AppLanguage.EN) "Service fee recorded (separate from expenses)" else "सेवा शुल्क दर्ज हुआ"
            )
        }
    }

    fun triggerEmergency(propertyId: String, type: EmergencyType, note: String) {
        _uiState.update { state ->
            val prop = state.properties.firstOrNull { it.id == propertyId } ?: state.selectedProperty
            val updatedProps = state.properties.map {
                if (it.id == prop.id) it.copy(status = PropertyStatus.URGENT) else it
            }
            val typeName = type.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
            val extra = if (note.isNotBlank()) " — $note" else ""
            val act = ActivityRecord(
                id = "act_${System.currentTimeMillis()}",
                propertyId = prop.id,
                timestamp = currentTimeStampIst(),
                responsibleUser = "${state.activeRole.name} (Escalation)",
                actionType = "EMERGENCY",
                summaryEn = "EMERGENCY ($typeName)$extra. Escalation triggered for ${prop.nameEn}.",
                summaryHi = "आपातकाल ($typeName)$extra दर्ज किया गया।"
            )
            val notif = NotificationLogItem(
                id = "emg_${System.currentTimeMillis()}",
                timestamp = currentShortTime(),
                channel = "SIMULATED URGENT WhatsApp + SMS + Email",
                recipient = "${prop.ownerName} (${prop.ownerPhone}) & ${prop.caretakerName} (${prop.caretakerPhone})",
                messageEn = "EMERGENCY ($typeName) at ${prop.nameEn}$extra",
                messageHi = "${prop.nameHi} में आपातकाल ($typeName)$extra"
            )
            val banner = if (state.language == AppLanguage.EN) {
                "SIMULATED EMERGENCY LOGGED: $typeName at ${prop.nameEn}"
            } else {
                "सिमुलेटेड आपातकालीन अलर्ट दर्ज: ${prop.nameHi} ($typeName)"
            }
            state.copy(
                properties = updatedProps,
                timeline = listOf(act) + state.timeline,
                notifications = listOf(notif) + state.notifications,
                activeEmergencyBanner = banner
            )
        }
    }

    private fun simulatedChannelLabel(c: NotificationChannels): String {
        val list = buildList {
            if (c.whatsapp) add("WhatsApp")
            if (c.sms) add("SMS")
            if (c.email) add("Email")
            if (c.inApp) add("In-App")
        }
        return "Simulated " + if (list.isEmpty()) "In-App" else list.joinToString(" + ")
    }
}
