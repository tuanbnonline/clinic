package vn.vietlife.reportservice.customerlookup.history.dto.request

import java.time.LocalDate
import java.util.UUID

data class CustomerRegisterHistorySearchRequest(
    var serviceTypeId: UUID? = UUID.fromString("1adcfb84-9cd3-4bdf-b5f9-7124939d043a"), // sys_category.id (SERVICE_TYPE:KB)
    var customerCode: String? = null,
    var customerName: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerPhone: String? = null,
    var customerAddress: String? = null,
    var registerDateStart: LocalDate? = null,
    var registerDateEnd: LocalDate? = null,
) {
    fun normalize(): CustomerRegisterHistorySearchRequest = apply {
        if (customerCode?.isBlank() == true) customerCode = null
        if (customerName?.isBlank() == true) customerName = null
        if (customerPhone?.isBlank() == true) customerPhone = null
        if (customerAddress?.isBlank() == true) customerAddress = null
    }
}