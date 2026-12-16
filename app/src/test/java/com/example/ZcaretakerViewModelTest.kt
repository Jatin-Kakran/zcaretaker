package com.example

import com.example.model.*
import com.example.viewmodel.ZcaretakerViewModel
import org.junit.Assert.*
import org.junit.Test

class ZcaretakerViewModelTest {

    @Test
    fun `sunrise residency and green heights sample properties match specification`() {
        val vm = ZcaretakerViewModel()
        val props = vm.uiState.value.properties
        assertEquals(2, props.size)

        val sunrise = props[0]
        assertEquals("Sunrise Residency", sunrise.nameEn)
        assertEquals(22000, sunrise.monthlyRentInr)
        assertEquals("Rahul Sharma", sunrise.renterName)
        assertEquals(PropertyStatus.GOOD, sunrise.status)
        assertEquals(RentStatus.PENDING, sunrise.rentStatus)

        val green = props[1]
        assertEquals("Green Heights", green.nameEn)
        assertEquals(18000, green.monthlyRentInr)
        assertEquals("Priya Verma", green.renterName)
        assertEquals(PropertyStatus.NEEDS_ATTENTION, green.status)
        assertEquals(RentStatus.RECEIVED, green.rentStatus)

        val greenQuote = vm.uiState.value.quotes.first { it.propertyId == green.id }
        assertEquals(850, greenQuote.quotedAmountInr)
        assertEquals(ApprovalStatus.PENDING, greenQuote.approvalStatus)
    }

    @Test
    fun `quote under configured limit is auto approved and over limit awaits owner`() {
        val vm = ZcaretakerViewModel()
        // Sunrise has ₹2,000 limit
        vm.submitRepairQuote("prop_sunrise", "Door hinge oil", "Lubricate hinge", "Raju", 1200, "06 Dec", null)
        assertEquals(ApprovalStatus.AUTO_APPROVED, vm.uiState.value.quotes.first().approvalStatus)

        // Over limit -> Pending -> Owner approves -> Complete with receipt adds to ledger
        vm.submitRepairQuote("prop_sunrise", "Motor pump repair", "Replace capacitor", "Suresh", 3500, "07 Dec", null)
        val pending = vm.uiState.value.quotes.first()
        assertEquals(ApprovalStatus.PENDING, pending.approvalStatus)

        vm.approveOrRejectQuote(pending.id, true)
        assertEquals(ApprovalStatus.APPROVED, vm.uiState.value.quotes.first { it.id == pending.id }.approvalStatus)

        val ledgerBefore = vm.uiState.value.ledger.size
        vm.completeRepairWithReceipt(pending.id, 3400, "BILL-801", "Tested OK", null)
        assertEquals(ledgerBefore + 1, vm.uiState.value.ledger.size)
    }

    @Test
    fun `renter issue workflow and emergency escalation log audit trail`() {
        val vm = ZcaretakerViewModel()
        vm.reportRenterIssue("prop_sunrise", IssueCategory.WATER_LEAKAGE, "Balcony drain clogged", null)
        val issue = vm.uiState.value.issues.first()
        assertEquals(IssueStatus.REPORTED, issue.status)

        vm.advanceIssueStatus(issue.id)
        assertEquals(IssueStatus.SEEN, vm.uiState.value.issues.first { it.id == issue.id }.status)
        vm.advanceIssueStatus(issue.id)
        assertEquals(IssueStatus.FIXING, vm.uiState.value.issues.first { it.id == issue.id }.status)
        vm.advanceIssueStatus(issue.id)
        assertEquals(IssueStatus.DONE, vm.uiState.value.issues.first { it.id == issue.id }.status)

        vm.triggerEmergency("prop_sunrise", EmergencyType.FIRE, "Kitchen smoke alarm")
        assertEquals(PropertyStatus.URGENT, vm.uiState.value.selectedProperty.status)
        assertTrue(vm.uiState.value.timeline.any { it.actionType == "EMERGENCY" })
    }
}
