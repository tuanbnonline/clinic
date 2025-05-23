package vn.vietlife.customerservice.business.service_customer_combo.dto.request

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class ServiceCustomerComboRequestDTO(
    //Thông tin hành chính
    //Neu ton tai benh nhan roi
    var customerId: Long? = null,

    //Neu chua ton tai benh nhan thi su dung cac thong tin sau
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var age: Int? = null,
    var gender: Long? = null,
    var phoneNumber: String? = null,
    var addressId: Long? = null,
    var addressDetail: String? = null,
    var fullAddress: String? = null,

    var email: String? = null,
    var nationalId: Long? = null,

    var siteId: Long? = null,

    var comboId: Long? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var employeeId: Long? = null,
    var isActive: Boolean? = null,

    var note: String? = null,
)
