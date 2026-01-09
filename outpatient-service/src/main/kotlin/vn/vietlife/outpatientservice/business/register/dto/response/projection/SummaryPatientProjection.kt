package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime

interface SummaryPatientProjection {
    fun getTotalPaymentOfServiceCombo(): BigDecimal?
    fun getTotalPaymentOfOutServiceCombo(): BigDecimal?
    fun getTotalPaymentOfPrescription(): BigDecimal?
    fun getTotalPaymentOfRetailPres(): BigDecimal?

    fun getNumberOfOutPatient(): Int?
    fun getNumberOfInPatient(): Int?

    fun getTotalPrescription(): Int?
    fun getTotalRetailPres(): Int?
    fun getLastVisitDate(): LocalDateTime?
    fun getDaysSinceLastVisit(): Int?
}