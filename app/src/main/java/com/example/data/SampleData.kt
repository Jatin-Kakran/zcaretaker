package com.example.data

import com.example.R
import com.example.model.*

object SampleData {

    fun availablePlans(): List<ServicePlanOption> = listOf(
        ServicePlanOption("plan_basic", "Basic Visit Plan", "बेसिक विज़िट प्लान", 1500),
        ServicePlanOption("plan_standard", "Standard NRI Care", "स्टैंडर्ड NRI केयर", 2500),
        ServicePlanOption("plan_premium", "Premium Full-Care", "प्रीमियम फुल-केयर", 4000)
    )

    fun defaultChecklist(): List<ChecklistItem> = listOf(
        ChecklistItem("walls", "Walls and paint condition", "दीवारें और पेंट की स्थिति", ChecklistState.GOOD),
        ChecklistItem("leaks", "Water leakage and dampness", "पानी रिसाव और सीलन", ChecklistState.GOOD),
        ChecklistItem("electricity", "Electricity and switches", "बिजली और स्विच", ChecklistState.GOOD),
        ChecklistItem("water", "Water supply", "पानी की सप्लाई", ChecklistState.GOOD),
        ChecklistItem("plumbing", "Plumbing and drainage", "प्लंबिंग और नाली", ChecklistState.GOOD),
        ChecklistItem("locks", "Locks and security", "ताले और सुरक्षा", ChecklistState.GOOD),
        ChecklistItem("cleanliness", "Cleanliness", "साफ़-सफ़ाई", ChecklistState.GOOD),
        ChecklistItem("tenant", "Tenant behaviour & maintenance", "किरायेदार व्यवहार और रखरखाव", ChecklistState.GOOD),
        ChecklistItem("neighbours", "Neighbours and encroachment", "पड़ोसी और अतिक्रमण जाँच", ChecklistState.GOOD)
    )

    fun initialProperties(): List<Property> = listOf(
        Property(
            id = "prop_sunrise",
            nameEn = "Sunrise Residency",
            nameHi = "सनराइज रेजीडेंसी",
            locationEn = "Sector 75, Noida, Uttar Pradesh",
            locationHi = "सेक्टर 75, नोएडा, उत्तर प्रदेश",
            heroDrawable = R.drawable.img_prop_bengaluru_1796493197662,
            status = PropertyStatus.GOOD,
            ownerName = "Anil Malhotra",
            ownerPhone = "+1 408-555-0182",
            ownerTimezoneNote = "California (PST) • 13.5 hrs behind IST",
            caretakerName = "Vikram Tiwari",
            caretakerPhone = "+91 98110 44210",
            renterName = "Rahul Sharma",
            renterPhone = "+91 98712 33019",
            renterShareLink = "https://zcaretaker.app/r/sunrise-75",
            monthlyRentInr = 22000,
            rentStatus = RentStatus.PENDING,
            rentPaidDate = null,
            rentReference = "Due by 07 Dec 2026",
            lastInspectionDate = "12 November 2026",
            nextVisitDate = "12 December 2026",
            autoApproveLimitInr = 2000,
            latestInspection = InspectionReport(
                id = "insp_sunrise_nov",
                monthLabel = "November 2026",
                timestampLabel = "12 Nov 2026 • 11:10 AM IST",
                gpsConsentGranted = true,
                gpsLocation = "28.5752° N, 77.3812° E (Simulated consent GPS)",
                caretakerName = "Vikram Tiwari",
                overallCondition = PropertyStatus.GOOD,
                observationsEn = "Flat is clean, well ventilated, and all electrical points and balcony locks work smoothly.",
                observationsHi = "फ़्लैट साफ़-सुथरा है। सभी बिजली स्विच और बालकनी के ताले सही काम कर रहे हैं।",
                recommendationsEn = "Schedule AC filter servicing before summer in March.",
                recommendationsHi = "मार्च से पहले AC फ़िल्टर सर्विस कराना अच्छा रहेगा।",
                urgentIssuesEn = "None",
                urgentIssuesHi = "कोई नहीं",
                caretakerRemarksEn = "Tenant Rahul Sharma maintains the flat responsibly.",
                caretakerRemarksHi = "किरायेदार राहुल शर्मा घर का अच्छा ध्यान रखते हैं।",
                checklist = defaultChecklist(),
                photos = listOf(
                    PhotoProof(
                        id = "sr_p1",
                        labelEn = "Living room check",
                        labelHi = "लिविंग रूम जाँच",
                        drawableRes = R.drawable.img_inspection_clean_1796493198132,
                        compressedSizeKb = 84
                    )
                ),
                hasWalkthroughVideo = true,
                videoDurationSec = 16
            ),
            inspectionHistory = listOf(
                InspectionReport(
                    id = "insp_sunrise_oct",
                    monthLabel = "October 2026",
                    timestampLabel = "12 Oct 2026 • 10:45 AM IST",
                    gpsConsentGranted = true,
                    gpsLocation = "28.5752° N, 77.3812° E (Simulated consent GPS)",
                    caretakerName = "Vikram Tiwari",
                    overallCondition = PropertyStatus.GOOD,
                    observationsEn = "Pre-Diwali cleaning completed. No seepage observed.",
                    observationsHi = "दीवाली से पहले सफ़ाई पूरी। कोई सीलन नहीं मिली।",
                    recommendationsEn = "None",
                    recommendationsHi = "कोई नहीं",
                    urgentIssuesEn = "None",
                    urgentIssuesHi = "कोई नहीं",
                    caretakerRemarksEn = "All good.",
                    caretakerRemarksHi = "सब ठीक है।",
                    checklist = defaultChecklist(),
                    photos = emptyList(),
                    hasWalkthroughVideo = false
                )
            ),
            vacancy = VacancyState(
                isVacant = false,
                previousTenant = "Deepak Joshi (2023–2025)",
                moveOutDate = "15 Feb 2025",
                moveOutInspectionDone = true,
                totalDepositInr = 44000,
                deductionInr = 2000,
                cleaningDone = true,
                tenantLeads = listOf(
                    TenantLead(
                        id = "lead_sr_1",
                        name = "Neha Kapoor",
                        profession = "Product Analyst (Noida Sec 62)",
                        statusEn = "Waitlist backup inquiry",
                        statusHi = "प्रतीक्षा सूची पूछताछ",
                        visitDate = "15 Dec 2026"
                    )
                )
            ),
            servicePlan = ServicePlan(
                clientName = "Anil Malhotra",
                propertyCount = 2,
                planId = "plan_standard",
                planNameEn = "Standard NRI Care",
                planNameHi = "स्टैंडर्ड NRI केयर",
                monthlyFeeInr = 2500,
                additionalChargesInr = 0,
                isPaidThisMonth = true,
                startDate = "01 Mar 2025",
                renewalDate = "01 Jan 2027",
                serviceHistory = listOf("Nov 2026: ₹2,500 Paid", "Oct 2026: ₹2,500 Paid")
            )
        ),
        Property(
            id = "prop_green",
            nameEn = "Green Heights",
            nameHi = "ग्रीन हाइट्स",
            locationEn = "Indirapuram, Ghaziabad, Uttar Pradesh",
            locationHi = "इंदिरापुरम, गाज़ियाबाद, उत्तर प्रदेश",
            heroDrawable = R.drawable.img_prop_pune_1796493197018,
            status = PropertyStatus.NEEDS_ATTENTION,
            ownerName = "Anil Malhotra",
            ownerPhone = "+1 408-555-0182",
            ownerTimezoneNote = "California (PST) • 13.5 hrs behind IST",
            caretakerName = "Vikram Tiwari",
            caretakerPhone = "+91 98110 44210",
            renterName = "Priya Verma",
            renterPhone = "+91 99104 77812",
            renterShareLink = "https://zcaretaker.app/r/green-heights",
            monthlyRentInr = 18000,
            rentStatus = RentStatus.RECEIVED,
            rentPaidDate = "02 Dec 2026",
            rentReference = "UPI-664218",
            lastInspectionDate = "18 November 2026",
            nextVisitDate = "18 December 2026",
            autoApproveLimitInr = 500, // Owner set strict ₹500 auto-limit here so ₹850 quote awaits approval
            latestInspection = InspectionReport(
                id = "insp_green_nov",
                monthLabel = "November 2026",
                timestampLabel = "18 Nov 2026 • 04:05 PM IST",
                gpsConsentGranted = true,
                gpsLocation = "28.6419° N, 77.3714° E (Simulated consent GPS)",
                caretakerName = "Vikram Tiwari",
                overallCondition = PropertyStatus.NEEDS_ATTENTION,
                observationsEn = "Bathroom tap washer worn out causing steady drip and mild dampness around sink joint.",
                observationsHi = "बाथरूम का नल टपक रहा है जिससे सिंक के पास हल्की नमी है।",
                recommendationsEn = "Approve ₹850 tap spindle & washer replacement.",
                recommendationsHi = "₹850 में नल स्पिंडल बदलने की मंज़ूरी दें।",
                urgentIssuesEn = "Bathroom tap leakage (non-emergency, needs plumber)",
                urgentIssuesHi = "बाथरूम नल रिसाव (प्लंबर की ज़रूरत)",
                caretakerRemarksEn = "Plumber quote obtained and uploaded for your approval.",
                caretakerRemarksHi = "प्लंबर का ₹850 कोटेशन आपकी मंज़ूरी के लिए भेजा है।",
                checklist = defaultChecklist().map {
                    if (it.id == "plumbing" || it.id == "leaks") {
                        it.copy(state = ChecklistState.NEEDS_ATTENTION, note = "Bathroom tap leakage")
                    } else it
                },
                photos = listOf(
                    PhotoProof(
                        id = "gh_p1",
                        labelEn = "Bathroom tap & damp corner",
                        labelHi = "बाथरूम नल और नमी",
                        drawableRes = R.drawable.img_issue_leak_1796493197041,
                        compressedSizeKb = 91
                    ),
                    PhotoProof(
                        id = "gh_p2",
                        labelEn = "Hall & balcony",
                        labelHi = "हॉल और बालकनी",
                        drawableRes = R.drawable.img_inspection_clean_1796493198132,
                        compressedSizeKb = 82
                    )
                ),
                hasWalkthroughVideo = true,
                videoDurationSec = 14
            ),
            inspectionHistory = emptyList(),
            vacancy = VacancyState(
                isVacant = false,
                previousTenant = "Sandeep Mehra",
                moveOutDate = "01 Apr 2025",
                moveOutInspectionDone = true,
                totalDepositInr = 36000,
                deductionInr = 1500,
                cleaningDone = true
            ),
            servicePlan = ServicePlan(
                clientName = "Anil Malhotra",
                propertyCount = 2,
                planId = "plan_basic",
                planNameEn = "Basic Visit Plan",
                planNameHi = "बेसिक विज़िट प्लान",
                monthlyFeeInr = 1500,
                additionalChargesInr = 0,
                isPaidThisMonth = false,
                startDate = "01 Apr 2025",
                renewalDate = "01 Jan 2027",
                serviceHistory = listOf("Nov 2026: ₹1,500 Paid", "Oct 2026: ₹1,500 Paid")
            )
        )
    )

    fun initialIssues(): List<PropertyIssue> = listOf(
        PropertyIssue(
            id = "iss_gh_1",
            propertyId = "prop_green",
            titleEn = "Bathroom tap leakage",
            titleHi = "बाथरूम का नल टपकना",
            description = "Water keeps dripping from the main bathroom tap even when closed tightly.",
            category = IssueCategory.PLUMBING,
            status = IssueStatus.SEEN,
            reportedBy = "Priya Verma (Renter)",
            reportedAt = "03 Dec 2026",
            photo = PhotoProof(
                id = "iss_gh_p",
                labelEn = "Photo uploaded by Priya",
                labelHi = "प्रिया द्वारा भेजी फ़ोटो",
                drawableRes = R.drawable.img_issue_leak_1796493197041,
                compressedSizeKb = 91
            ),
            repairCommentEn = "Vikram checked the tap. Submitted ₹850 plumber quotation for owner approval.",
            repairCommentHi = "विक्रम ने जाँच कर ली है। ₹850 का कोटेशन मालिक की मंज़ूरी के लिए भेजा गया है।"
        )
    )

    fun initialQuotes(): List<RepairQuote> = listOf(
        RepairQuote(
            id = "q_gh_1",
            propertyId = "prop_green",
            issueId = "iss_gh_1",
            problemDescriptionEn = "Bathroom tap leakage",
            problemDescriptionHi = "बाथरूम नल रिसाव",
            proposedRepairEn = "Replace brass spindle & heavy-duty tap cartridge",
            proposedRepairHi = "ब्रास स्पिंडल और नया टैप कार्ट्रिज बदलना",
            contractorDetails = "Mahesh Plumbing Works • +91 98182 11204",
            quotedAmountInr = 850,
            estimatedCompletionDate = "06 Dec 2026",
            approvalStatus = ApprovalStatus.PENDING,
            createdAt = "04 Dec 2026",
            beforePhoto = PhotoProof(
                id = "q_gh_before",
                labelEn = "Before repair",
                labelHi = "मरम्मत से पहले",
                drawableRes = R.drawable.img_issue_leak_1796493197041
            )
        )
    )

    fun initialLedger(): List<LedgerEntry> = listOf(
        LedgerEntry(
            id = "l_gh_1",
            propertyId = "prop_green",
            dateLabel = "02 Dec 2026",
            titleEn = "December Rent — Priya Verma",
            titleHi = "दिसंबर किराया — प्रिया वर्मा",
            type = LedgerType.RENT_INCOME,
            amountInr = 18000,
            paymentReference = "UPI-664218",
            hasReceipt = true,
            receiptCode = "RENT-DEC-GH"
        ),
        LedgerEntry(
            id = "l_gh_2",
            propertyId = "prop_green",
            dateLabel = "01 Dec 2026",
            titleEn = "Society Maintenance (Dec)",
            titleHi = "सोसाइटी मेंटेनेंस (दिसं)",
            type = LedgerType.SOCIETY_CHARGE,
            amountInr = 2200,
            hasReceipt = true,
            receiptCode = "GH-SOC-112"
        ),
        LedgerEntry(
            id = "l_sr_1",
            propertyId = "prop_sunrise",
            dateLabel = "01 Dec 2026",
            titleEn = "Society Maintenance (Dec)",
            titleHi = "सोसाइटी मेंटेनेंस (दिसं)",
            type = LedgerType.SOCIETY_CHARGE,
            amountInr = 2800,
            hasReceipt = true,
            receiptCode = "SR-SOC-409"
        ),
        LedgerEntry(
            id = "l_sr_2",
            propertyId = "prop_sunrise",
            dateLabel = "01 Dec 2026",
            titleEn = "ZCaretaker Monthly Plan Fee",
            titleHi = "ZCaretaker मासिक सेवा शुल्क",
            type = LedgerType.CARETAKER_SERVICE_FEE,
            amountInr = 2500,
            hasReceipt = true,
            receiptCode = "ZC-SR-12"
        )
    )

    fun initialDocs(): List<DocumentDeadline> = listOf(
        DocumentDeadline(
            id = "d_sr_1",
            propertyId = "prop_sunrise",
            category = DocCategory.RENT_AGREEMENT,
            titleEn = "11-Month Rent Agreement (Rahul Sharma)",
            titleHi = "11-माह किराया अनुबंध (राहुल शर्मा)",
            issueDate = "01 Mar 2026",
            expiryOrDueDate = "31 Jan 2027",
            renewalDate = "15 Jan 2027",
            reminderSchedule = "7 days & 2 days before",
            isPaidOrActive = true,
            reminderEnabled = true
        ),
        DocumentDeadline(
            id = "d_sr_2",
            propertyId = "prop_sunrise",
            category = DocCategory.ELECTRICITY_BILL,
            titleEn = "NPCL Electricity Bill (Noida Sec 75)",
            titleHi = "NPCL बिजली बिल (नोएडा से. 75)",
            issueDate = "01 Dec 2026",
            expiryOrDueDate = "14 Dec 2026",
            renewalDate = "14 Dec 2026",
            amountInr = 2140,
            isPaidOrActive = false,
            reminderEnabled = true
        ),
        DocumentDeadline(
            id = "d_sr_3",
            propertyId = "prop_sunrise",
            category = DocCategory.PROPERTY_TAX,
            titleEn = "Noida Authority Lease Rent / Tax",
            titleHi = "नोएडा अथॉरिटी प्रॉपर्टी टैक्स",
            issueDate = "01 Apr 2026",
            expiryOrDueDate = "31 Mar 2027",
            renewalDate = "15 Mar 2027",
            amountInr = 6800,
            isPaidOrActive = true,
            reminderEnabled = true
        ),
        DocumentDeadline(
            id = "d_gh_1",
            propertyId = "prop_green",
            category = DocCategory.WATER_BILL,
            titleEn = "Ghaziabad Jal Nigam Water Bill",
            titleHi = "गाज़ियाबाद जल निगम पानी बिल",
            issueDate = "01 Dec 2026",
            expiryOrDueDate = "16 Dec 2026",
            renewalDate = "16 Dec 2026",
            amountInr = 540,
            isPaidOrActive = false,
            reminderEnabled = true
        ),
        DocumentDeadline(
            id = "d_gh_2",
            propertyId = "prop_green",
            category = DocCategory.PROPERTY_INSURANCE,
            titleEn = "Home Structure & Fire Insurance",
            titleHi = "घर और आग बीमा पॉलिसी",
            issueDate = "10 Jan 2026",
            expiryOrDueDate = "09 Jan 2027",
            renewalDate = "02 Jan 2027",
            amountInr = 4200,
            isPaidOrActive = true,
            reminderEnabled = true
        )
    )

    fun initialFamily(): List<FamilyMember> = listOf(
        FamilyMember(
            id = "fam_1",
            name = "Kamla Malhotra",
            relationEn = "Mother (View-Only)",
            relationHi = "माँ (केवल देखने के लिए)",
            contact = "+91 98101 22901",
            canViewDocuments = true,
            canApproveRepairs = false
        ),
        FamilyMember(
            id = "fam_2",
            name = "Ritu Khanna",
            relationEn = "Sister (View-Only)",
            relationHi = "बहन (केवल देखने के लिए)",
            contact = "+44 7700 900412",
            canViewDocuments = false,
            canApproveRepairs = false
        )
    )

    fun initialNotifications(): List<NotificationLogItem> = listOf(
        NotificationLogItem(
            id = "n_1",
            timestamp = "04 Dec • 02:15 PM IST",
            channel = "Simulated WhatsApp + Email",
            recipient = "Anil Malhotra (Owner)",
            messageEn = "Green Heights: Plumber quotation ₹850 submitted for Bathroom tap leakage (Pending Approval).",
            messageHi = "ग्रीन हाइट्स: बाथरूम नल रिसाव के लिए ₹850 का कोटेशन मंज़ूरी के लिए भेजा गया।"
        ),
        NotificationLogItem(
            id = "n_2",
            timestamp = "02 Dec • 05:30 PM IST",
            channel = "Simulated WhatsApp + SMS",
            recipient = "Anil Malhotra & Kamla",
            messageEn = "Green Heights: December rent ₹18,000 received from Priya Verma (Ref: UPI-664218).",
            messageHi = "ग्रीन हाइट्स: प्रिया वर्मा से दिसंबर किराया ₹18,000 प्राप्त हुआ।"
        )
    )

    fun initialTimeline(): List<ActivityRecord> = listOf(
        ActivityRecord(
            id = "act_1",
            propertyId = "prop_green",
            timestamp = "04 Dec 2026 • 02:15 PM IST",
            responsibleUser = "Vikram Tiwari (Caretaker)",
            actionType = "REPAIR_QUOTE",
            summaryEn = "Submitted ₹850 plumber quotation (Mahesh Plumbing Works) for Bathroom tap leakage.",
            summaryHi = "बाथरूम नल रिसाव के लिए ₹850 का प्लंबर कोटेशन जमा किया।"
        ),
        ActivityRecord(
            id = "act_2",
            propertyId = "prop_green",
            timestamp = "03 Dec 2026 • 09:40 AM IST",
            responsibleUser = "Priya Verma (Renter)",
            actionType = "ISSUE_REPORTED",
            summaryEn = "Reported Bathroom tap leakage with photo via property link.",
            summaryHi = "प्रॉपर्टी लिंक से फ़ोटो के साथ बाथरूम नल रिसाव की शिकायत भेजी।"
        ),
        ActivityRecord(
            id = "act_3",
            propertyId = "prop_green",
            timestamp = "02 Dec 2026 • 05:30 PM IST",
            responsibleUser = "Vikram Tiwari (Caretaker)",
            actionType = "RENT_RECORDED",
            summaryEn = "Recorded ₹18,000 rent received (Ref: UPI-664218).",
            summaryHi = "₹18,000 किराया प्राप्ति दर्ज की (Ref: UPI-664218)।"
        ),
        ActivityRecord(
            id = "act_4",
            propertyId = "prop_sunrise",
            timestamp = "01 Dec 2026 • 11:00 AM IST",
            responsibleUser = "Vikram Tiwari (Caretaker)",
            actionType = "EXPENSE_LOGGED",
            summaryEn = "Logged Society Maintenance ₹2,800 with receipt SR-SOC-409.",
            summaryHi = "सोसाइटी मेंटेनेंस ₹2,800 रसीद SR-SOC-409 के साथ दर्ज किया।"
        ),
        ActivityRecord(
            id = "act_5",
            propertyId = "prop_sunrise",
            timestamp = "12 Nov 2026 • 11:10 AM IST",
            responsibleUser = "Vikram Tiwari (Caretaker)",
            actionType = "INSPECTION_SAVED",
            summaryEn = "Completed November monthly inspection (9/9 Good) & published 1-min PDF report.",
            summaryHi = "नवंबर का मासिक निरीक्षण (9/9 ठीक) पूरा कर PDF रिपोर्ट भेजी।"
        )
    )
}
