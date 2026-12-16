package com.example.ui

import com.example.model.*

data class ZcText(val en: String, val hi: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.EN) en else hi
}

object AppStrings {
    val tagline = ZcText("Your Property. Our Responsibility.", "आपकी प्रॉपर्टी। हमारी ज़िम्मेदारी।")
    val prototypeBadge = ZcText(
        "Prototype Mode • Local sample data • GPS, WhatsApp & payments are simulated",
        "प्रोटोटाइप मोड • लोकल सैंपल डेटा • GPS, WhatsApp और भुगतान सिमुलेटेड हैं"
    )
    val lowDataOn = ZcText("Low-data mode • Compressed", "कम डेटा मोड • संपीड़ित")
    val lowDataOff = ZcText("Standard sync", "सामान्य सिंक")
    val emergencyBtn = ZcText("Emergency", "आपातकाल")
    val emergencyTitle = ZcText("Trigger Emergency Escalation", "आपातकालीन अलर्ट भेजें")
    val emergencySub = ZcText(
        "Simulated alert: records property, time & category and logs WhatsApp, SMS & Email notifications.",
        "सिमुलेटेड अलर्ट: प्रॉपर्टी, समय और प्रकार दर्ज कर WhatsApp, SMS और ईमेल सूचना लॉग करता है।"
    )
    val cancel = ZcText("Cancel", "रद्द करें")
    val sendAlertNow = ZcText("Trigger Emergency Alert", "आपातकालीन अलर्ट भेजें")

    fun roleLabel(role: UserRole, lang: AppLanguage): String = when (role) {
        UserRole.OWNER -> if (lang == AppLanguage.EN) "Owner (NRI)" else "मालिक (NRI)"
        UserRole.CARETAKER -> if (lang == AppLanguage.EN) "Caretaker" else "केयरटेकर"
        UserRole.RENTER -> if (lang == AppLanguage.EN) "Renter" else "किरायेदार"
    }

    fun propertyStatus(status: PropertyStatus, lang: AppLanguage): String = when (status) {
        PropertyStatus.GOOD -> if (lang == AppLanguage.EN) "Good" else "अच्छी स्थिति"
        PropertyStatus.NEEDS_ATTENTION -> if (lang == AppLanguage.EN) "Needs Attention" else "ध्यान चाहिए"
        PropertyStatus.URGENT -> if (lang == AppLanguage.EN) "Urgent" else "तुरंत ध्यान दें"
    }

    fun checklistState(state: ChecklistState, lang: AppLanguage): String = when (state) {
        ChecklistState.GOOD -> if (lang == AppLanguage.EN) "Good" else "ठीक"
        ChecklistState.NEEDS_ATTENTION -> if (lang == AppLanguage.EN) "Attention" else "ध्यान"
        ChecklistState.URGENT -> if (lang == AppLanguage.EN) "Urgent" else "तुरंत"
        ChecklistState.NOT_CHECKED -> if (lang == AppLanguage.EN) "Not Checked" else "जाँच बाकी"
    }

    fun rentStatus(status: RentStatus, lang: AppLanguage): String = when (status) {
        RentStatus.RECEIVED -> if (lang == AppLanguage.EN) "Received" else "प्राप्त हुआ"
        RentStatus.PENDING -> if (lang == AppLanguage.EN) "Pending" else "बाकी है"
        RentStatus.OVERDUE -> if (lang == AppLanguage.EN) "Overdue" else "समय से ज़्यादा बाकी"
        RentStatus.VACANT -> if (lang == AppLanguage.EN) "Vacant" else "खाली है"
    }

    fun issueStatus(status: IssueStatus, lang: AppLanguage): String = when (status) {
        IssueStatus.REPORTED -> if (lang == AppLanguage.EN) "Reported" else "रिपोर्ट हुआ"
        IssueStatus.SEEN -> if (lang == AppLanguage.EN) "Seen" else "देखा गया"
        IssueStatus.FIXING -> if (lang == AppLanguage.EN) "Fixing" else "काम जारी"
        IssueStatus.DONE -> if (lang == AppLanguage.EN) "Done" else "ठीक हुआ"
    }

    fun issueCategory(category: IssueCategory, lang: AppLanguage): String = when (category) {
        IssueCategory.PLUMBING -> if (lang == AppLanguage.EN) "Plumbing" else "प्लंबिंग / नल"
        IssueCategory.ELECTRICITY -> if (lang == AppLanguage.EN) "Electricity" else "बिजली"
        IssueCategory.WATER_LEAKAGE -> if (lang == AppLanguage.EN) "Water leakage" else "पानी रिसाव"
        IssueCategory.STRUCTURAL_DAMAGE -> if (lang == AppLanguage.EN) "Structural damage" else "ढाँचा / दीवार नुकसान"
        IssueCategory.LOCKS_SECURITY -> if (lang == AppLanguage.EN) "Locks & security" else "ताले और सुरक्षा"
        IssueCategory.CLEANING -> if (lang == AppLanguage.EN) "Cleaning" else "सफ़ाई"
        IssueCategory.OTHER -> if (lang == AppLanguage.EN) "Other" else "अन्य"
    }

    fun approvalStatus(status: ApprovalStatus, lang: AppLanguage): String = when (status) {
        ApprovalStatus.PENDING -> if (lang == AppLanguage.EN) "Pending Approval" else "मंज़ूरी बाकी"
        ApprovalStatus.APPROVED -> if (lang == AppLanguage.EN) "Approved" else "मंज़ूर"
        ApprovalStatus.AUTO_APPROVED -> if (lang == AppLanguage.EN) "Auto-Approved" else "ऑटो-मंज़ूर"
        ApprovalStatus.REJECTED -> if (lang == AppLanguage.EN) "Rejected" else "अस्वीकृत"
    }

    fun emergencyType(type: EmergencyType, lang: AppLanguage): String = when (type) {
        EmergencyType.FIRE -> if (lang == AppLanguage.EN) "Fire" else "आग / धुआँ"
        EmergencyType.MAJOR_WATER_LEAKAGE -> if (lang == AppLanguage.EN) "Major water leakage" else "बड़ा पानी रिसाव"
        EmergencyType.BREAK_IN -> if (lang == AppLanguage.EN) "Break-in" else "चोरी / अनधिकृत प्रवेश"
        EmergencyType.ELECTRICAL_EMERGENCY -> if (lang == AppLanguage.EN) "Electrical emergency" else "बिजली आपातकाल"
        EmergencyType.STRUCTURAL_DANGER -> if (lang == AppLanguage.EN) "Structural danger" else "इमारत / छत खतरा"
        EmergencyType.OTHER_URGENT -> if (lang == AppLanguage.EN) "Other urgent situation" else "अन्य आपात स्थिति"
    }

    fun docCategory(cat: DocCategory, lang: AppLanguage): String = when (cat) {
        DocCategory.RENT_AGREEMENT -> if (lang == AppLanguage.EN) "Rent agreement" else "किराया अनुबंध"
        DocCategory.PROPERTY_TAX -> if (lang == AppLanguage.EN) "Property tax" else "प्रॉपर्टी टैक्स"
        DocCategory.ELECTRICITY_BILL -> if (lang == AppLanguage.EN) "Electricity bill" else "बिजली बिल"
        DocCategory.WATER_BILL -> if (lang == AppLanguage.EN) "Water bill" else "पानी बिल"
        DocCategory.SOCIETY_MAINTENANCE -> if (lang == AppLanguage.EN) "Society maintenance" else "सोसाइटी मेंटेनेंस"
        DocCategory.PROPERTY_INSURANCE -> if (lang == AppLanguage.EN) "Property insurance" else "प्रॉपर्टी बीमा"
        DocCategory.OTHER -> if (lang == AppLanguage.EN) "Other document" else "अन्य दस्तावेज़"
    }

    // Navigation Tabs
    val navHome = ZcText("Overview", "मुख्य")
    val navIssues = ZcText("Repairs", "मरम्मत")
    val navMoney = ZcText("Money", "हिसाब")
    val navDocs = ZcText("Trust & Docs", "दस्तावेज़")

    val navVisits = ZcText("Visits", "विज़िट")
    val navRepairs = ZcText("Repairs", "मरम्मत")
    val navLedger = ZcText("Ops & Plans", "खाता/प्लान")

    // Owner Overview
    val nextVisit = ZcText("Next Visit", "अगली विज़िट")
    val lastInspection = ZcText("Last Inspection", "पिछला निरीक्षण")
    val thisMonthRent = ZcText("Monthly Rent", "मासिक किराया")
    val openIssues = ZcText("Open Issues", "खुली समस्याएँ")
    val oneMinReport = ZcText("1-Minute Inspection Report", "1-मिनट निरीक्षण रिपोर्ट")
    val downloadPdf = ZcText("Download PDF", "PDF डाउनलोड")
    val approve = ZcText("APPROVE", "मंज़ूर करें")
    val reject = ZcText("REJECT", "अस्वीकार")
    val pendingApprovalHeading = ZcText("Pending Repair Approval", "मरम्मत मंज़ूरी आवश्यक")
    val vacancyModeTitle = ZcText("Vacancy & Move-Out Mode", "खाली घर और नया किरायेदार")
    val familyAccessTitle = ZcText("Family View-Only Access", "परिवार एक्सेस")
    val addFamilyMember = ZcText("Invite Family Member", "परिवार सदस्य जोड़ें")
    val alertsTitle = ZcText("Notification Preferences (Simulated)", "अलर्ट सेटिंग्स (सिमुलेटेड)")
    val timelineTitle = ZcText("Property Activity Timeline (Audit Trail)", "प्रॉपर्टी गतिविधि टाइमलाइन")
    val servicePlanTitle = ZcText("Caretaker Service Plan", "केयरटेकर सेवा प्लान")

    // Money & CA
    val monthlyStatement = ZcText("Monthly Statement (INR)", "मासिक हिसाब (₹)")
    val exportCaPdf = ZcText("Download PDF (CA)", "PDF डाउनलोड (CA)")
    val exportCaCsv = ZcText("Download CSV (CA)", "CSV डाउनलोड (CA)")

    // Caretaker
    val startInspection = ZcText("Start Monthly Inspection", "मासिक निरीक्षण शुरू करें")
    val publishReport = ZcText("Save & Publish Report", "रिपोर्ट सेव और प्रकाशित करें")
    val sendQuote = ZcText("Submit Repair Quotation", "मरम्मत कोटेशन भेजें")
    val logExpense = ZcText("Record Rent or Expense", "किराया या खर्च दर्ज करें")
    val advanceStatus = ZcText("Update Status", "स्थिति आगे बढ़ाएँ")
    val addPhoto = ZcText("Add Photo", "फ़ोटो जोड़ें")

    // Renter
    val renterHeaderSub = ZcText(
        "No app install or signup needed • Secure link access (Simulated)",
        "बिना ऐप इंस्टॉल या साइन-अप के • सुरक्षित लिंक एक्सेस (सिमुलेटेड)"
    )
    val whatIsWrong = ZcText("Report a Problem", "समस्या की रिपोर्ट करें")
    val describeShort = ZcText("Short description", "संक्षिप्त विवरण")
    val sendToCaretaker = ZcText("Submit Problem", "समस्या भेजें")
}
