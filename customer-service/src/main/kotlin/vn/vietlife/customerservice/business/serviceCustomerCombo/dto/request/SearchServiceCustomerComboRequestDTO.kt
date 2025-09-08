package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request

import java.time.LocalDate
import java.util.*

data class SearchServiceCustomerComboRequestDTO(
    var patientId: UUID? = null,
    var patientCode: String? = null,
    var patientName: String? = null,
    var employeeId: UUID? = null,
    var comboName: String? = null,
    var activeDate: LocalDate? = null,
    var expiredDate: LocalDate? = null,
    var contractDate: LocalDate? = null,
    var activeDateFrom: LocalDate? = null,
    var expiredDateFrom: LocalDate? = null,
    var contractDateFrom: LocalDate? = null,
    var activeDateTo: LocalDate? = null,
    var expiredDateTo: LocalDate? = null,
    var contractDateTo: LocalDate? = null,
    var status: ServiceCustomerComboStatus? = null,
    var isActive: Boolean? = null,
    var serviceCustomerComboId: UUID? = null,
)

enum class ServiceCustomerComboStatus {
    NEW,
    EFFECTIVE,
    EXPIRED,
}

data class ComboServiceCustomerUpdateUsageCount (
    var comboId: UUID?,
    var sId: UUID?,
)
