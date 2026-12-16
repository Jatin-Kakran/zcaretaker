package com.example.model

import androidx.annotation.DrawableRes

enum class AppLanguage { EN, HI }

enum class UserRole { OWNER, CARETAKER, RENTER }

enum class PropertyStatus { GOOD, NEEDS_ATTENTION, URGENT }

enum class RentStatus { RECEIVED, PENDING, OVERDUE, VACANT }

enum class ChecklistState { GOOD, NEEDS_ATTENTION, URGENT, NOT_CHECKED }

enum class IssueStatus { REPORTED, SEEN, FIXING, DONE }

enum class IssueCategory {
    PLUMBING,
    ELECTRICITY,
    WATER_LEAKAGE,
    STRUCTURAL_DAMAGE,
    LOCKS_SECURITY,
    CLEANING,
    OTHER
}

enum class ApprovalStatus { PENDING, APPROVED, AUTO_APPROVED, REJECTED }

enum class EmergencyType {
    FIRE,
    MAJOR_WATER_LEAKAGE,
    BREAK_IN,
    ELECTRICAL_EMERGENCY,
    STRUCTURAL_DANGER,
    OTHER_URGENT
}

enum class DocCategory {
    RENT_AGREEMENT,
    PROPERTY_TAX,
    ELECTRICITY_BILL,
    WATER_BILL,
    SOCIETY_MAINTENANCE,
    PROPERTY_INSURANCE,
    OTHER
}

enum class LedgerType {
    RENT_INCOME,
    REPAIR_EXPENSE,
    MAINTENANCE_CHARGE,
    CLEANING_EXPENSE,
    SOCIETY_CHARGE,
    MISC_EXPENSE,
    CARETAKER_SERVICE_FEE
}

data class PhotoProof(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    @DrawableRes val drawableRes: Int? = null,
    val pickedUri: String? = null,
    val compressedSizeKb: Int = 88
)

data class ChecklistItem(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val state: ChecklistState = ChecklistState.GOOD,
    val note: String = ""
)

data class InspectionReport(
    val id: String,
    val monthLabel: String,
    val timestampLabel: String,
    val gpsConsentGranted: Boolean,
    val gpsLocation: String,
    val caretakerName: String,
    val overallCondition: PropertyStatus,
    val observationsEn: String,
    val observationsHi: String,
    val recommendationsEn: String,
    val recommendationsHi: String,
    val urgentIssuesEn: String,
    val urgentIssuesHi: String,
    val caretakerRemarksEn: String,
    val caretakerRemarksHi: String,
    val checklist: List<ChecklistItem>,
    val photos: List<PhotoProof>,
    val hasWalkthroughVideo: Boolean = true,
    val videoDurationSec: Int = 18,
    val isLockedAuditRecord: Boolean = true
)

data class PropertyIssue(
    val id: String,
    val propertyId: String,
    val titleEn: String,
    val titleHi: String,
    val description: String,
    val category: IssueCategory,
    val status: IssueStatus,
    val reportedBy: String,
    val reportedAt: String,
    val photo: PhotoProof? = null,
    val afterPhoto: PhotoProof? = null,
    val repairCommentEn: String,
    val repairCommentHi: String
)

data class RepairQuote(
    val id: String,
    val propertyId: String,
    val issueId: String?,
    val problemDescriptionEn: String,
    val problemDescriptionHi: String,
    val proposedRepairEn: String,
    val proposedRepairHi: String,
    val contractorDetails: String,
    val quotedAmountInr: Int,
    val estimatedCompletionDate: String,
    val approvalStatus: ApprovalStatus,
    val createdAt: String,
    val beforePhoto: PhotoProof? = null,
    val afterPhoto: PhotoProof? = null,
    val receiptNumber: String? = null,
    val actualExpenseInr: Int? = null,
    val completionNotes: String? = null
)

data class LedgerEntry(
    val id: String,
    val propertyId: String,
    val dateLabel: String,
    val titleEn: String,
    val titleHi: String,
    val type: LedgerType,
    val amountInr: Int,
    val paymentReference: String? = null,
    val hasReceipt: Boolean = true,
    val receiptCode: String? = null,
    val isLockedAuditRecord: Boolean = true,
    val correctionNote: String? = null
)

data class DocumentDeadline(
    val id: String,
    val propertyId: String,
    val category: DocCategory,
    val titleEn: String,
    val titleHi: String,
    val issueDate: String,
    val expiryOrDueDate: String,
    val renewalDate: String,
    val reminderSchedule: String = "7 days & 2 days before",
    val amountInr: Int? = null,
    val isPaidOrActive: Boolean = false,
    val reminderEnabled: Boolean = true,
    val attachedUri: String? = null
)

data class FamilyMember(
    val id: String,
    val name: String,
    val relationEn: String,
    val relationHi: String,
    val contact: String,
    val canViewDocuments: Boolean = true,
    val canApproveRepairs: Boolean = false
)

data class TenantLead(
    val id: String,
    val name: String,
    val profession: String,
    val statusEn: String,
    val statusHi: String,
    val visitDate: String
)

data class VacancyState(
    val isVacant: Boolean,
    val previousTenant: String = "",
    val moveOutDate: String = "",
    val moveOutInspectionDone: Boolean = false,
    val damageAssessmentEn: String = "No major structural damage",
    val damageAssessmentHi: String = "कोई बड़ा नुकसान नहीं",
    val totalDepositInr: Int = 0,
    val deductionInr: Int = 0,
    val outstandingRentInr: Int = 0,
    val cleaningDone: Boolean = false,
    val repairRequirementsEn: String = "Minor paint touch-up",
    val repairRequirementsHi: String = "हल्का पेंट टच-अप",
    val readyForRent: Boolean = false,
    val tenantLeads: List<TenantLead> = emptyList()
)

data class ServicePlanOption(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val monthlyFeeInr: Int
)

data class ServicePlan(
    val clientName: String,
    val propertyCount: Int,
    val planId: String,
    val planNameEn: String,
    val planNameHi: String,
    val monthlyFeeInr: Int,
    val additionalChargesInr: Int = 0,
    val isPaidThisMonth: Boolean,
    val startDate: String,
    val renewalDate: String,
    val serviceHistory: List<String>
)

data class NotificationChannels(
    val whatsapp: Boolean = true,
    val sms: Boolean = true,
    val email: Boolean = true,
    val inApp: Boolean = true
)

data class NotificationLogItem(
    val id: String,
    val timestamp: String,
    val channel: String,
    val recipient: String,
    val messageEn: String,
    val messageHi: String
)

data class ActivityRecord(
    val id: String,
    val propertyId: String,
    val timestamp: String,
    val responsibleUser: String,
    val actionType: String,
    val summaryEn: String,
    val summaryHi: String,
    val isImmutable: Boolean = true
)

data class Property(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val locationEn: String,
    val locationHi: String,
    @DrawableRes val heroDrawable: Int,
    val status: PropertyStatus,
    val ownerName: String,
    val ownerPhone: String,
    val ownerTimezoneNote: String,
    val caretakerName: String,
    val caretakerPhone: String,
    val renterName: String?,
    val renterPhone: String?,
    val renterShareLink: String,
    val monthlyRentInr: Int,
    val rentStatus: RentStatus,
    val rentPaidDate: String?,
    val rentReference: String?,
    val lastInspectionDate: String,
    val nextVisitDate: String,
    val autoApproveLimitInr: Int,
    val latestInspection: InspectionReport,
    val inspectionHistory: List<InspectionReport>,
    val vacancy: VacancyState,
    val servicePlan: ServicePlan
)
