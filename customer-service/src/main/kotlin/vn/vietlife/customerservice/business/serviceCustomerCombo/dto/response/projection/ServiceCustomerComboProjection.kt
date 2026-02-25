package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection

import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface ServiceCustomerComboProjection {
    fun getId(): UUID?
    fun getCustomerCode(): String?
    fun getCustomerName(): String?
    fun getCustomerGender(): String?
    fun getCustomerYearOfBirth(): Long?
    fun getCustomerFullAdd(): String?
    fun getComboName(): String?
    fun getComboCode(): String?
    fun getPriceSell(): BigDecimal?
    fun getEmployeeName(): String?
    fun getContractTime(): LocalDateTime?
    fun getActiveTime(): LocalDateTime?
    fun getExpiredTime(): LocalDateTime?
    fun getIsActive(): String?
    fun getStatus(): String?
    fun getPaymentStatus(): CustomerPaymentStatus?
    fun getIsMainCustomer(): Boolean?
}