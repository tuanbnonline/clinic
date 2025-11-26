package vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

interface ServiceComboCustomerMemberProjection {
    fun getServiceComboCustomerMemberId(): UUID?
    fun getServiceComboCustomerId(): UUID?
    fun getCustomerCode(): String?
    fun getCustomerName(): String?
    fun getCustomerGender(): String?
    fun getCustomerGenderId(): String?
    fun getCustomerYearOfBirth(): Long?
    fun getCustomerFullAdd(): String?
    fun getComboName(): String?
    fun getComboCode(): String?
    fun getComboId(): String?
    fun getPriceSell(): BigDecimal?
    fun getEmployeeName(): String?
    fun getContractTime(): LocalDateTime?
    fun getContractNumber(): String?
    fun getActiveTime(): LocalDateTime?
    fun getExpiredTime(): LocalDateTime?
    fun getCustomerDateOfBirth(): Date?
    fun getIsActive(): String?
    fun getStatus(): String?
    fun getPaymentStatus(): String?
    fun getIsMainCustomer(): String?
    fun getCustomerPhoneNumber(): String?
    fun getCustomerEmail(): String?
    fun getCustomerNational(): String?
    fun getCustomerNationalId(): String?
}