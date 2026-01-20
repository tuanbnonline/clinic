package vn.vietlife.reportservice.customerlookup.survey.dto.request

import java.time.LocalDate
import java.util.UUID

data class CustomerSurveySearchRequest(
    var customerCode: String? = null,
    var customerName: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerPhone: String? = null,
    var customerAddress: String? = null,
    var registerDateStart: LocalDate? = null,
    var registerDateEnd: LocalDate? = null,
) {
    fun normalize(): CustomerSurveySearchRequest = apply {
        if (customerCode?.isBlank() == true) customerCode = null
        if (customerName?.isBlank() == true) customerName = null
        if (customerPhone?.isBlank() == true) customerPhone = null
        if (customerAddress?.isBlank() == true) customerAddress = null
    }
}