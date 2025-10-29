package vn.vietlife.customerservice.business.servicecustomercombo.dto.request

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ServiceCustomerComboRequestDTO(
    //Thông tin hành chính
    //Neu ton tai benh nhan roi
    var customerId: UUID? = null,

    //Neu chua ton tai benh nhan thi su dung cac thong tin sau
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var age: Int? = null,
    var gender: UUID? = null,
    var phoneNumber: String? = null,
    var addressId: UUID? = null,
    var addressDetail: String? = null,
    var fullAddress: String? = null,

    var email: String? = null,
    var nationalId: UUID? = null,

    var siteId: UUID? = null,

    var comboId: UUID? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var employeeId: UUID? = null,
    var isActive: Boolean? = null,

    var note: String? = null,
)
