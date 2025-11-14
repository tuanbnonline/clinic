package vn.vietlife.reportservice.customerlookup.history.dto.response

import java.time.LocalDate

interface CustomerRegisterHistoryProjection {
    fun getSiteName(): String?
    fun getRegisterCode(): String?
    fun getCustomerCode(): String?
    fun getCustomerName(): String?
    fun getCustomerGender(): String?
    fun getCustomerDob(): LocalDate?
    fun getCustomerPhone(): String?
    fun getCustomerAddress(): String?
    fun getRegisterDate(): LocalDate?
    fun getServiceNames(): String?
    fun getServiceReason(): String?
}