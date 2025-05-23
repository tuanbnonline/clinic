package vn.vietlife.customerservice.business.service_customer_combo.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime

interface ServiceCustomerComboProjection {
    fun getId(): Long?
    fun getCustomerCode(): String?
    fun getCustomerName(): String?
    fun getCustomerGender(): String?
    fun getCustomerYearOfBirth(): Long?
    fun getCustomerFullAdd(): String?
    fun getComboName(): String?
    fun getPriceSell(): BigDecimal?
    fun getEmployeeName(): String?
    fun getContractTime(): LocalDateTime?
    fun getActiveTime(): LocalDateTime?
    fun getExpiredTime(): LocalDateTime?
    fun getIsActive(): String?
    fun getStatus(): String?
}