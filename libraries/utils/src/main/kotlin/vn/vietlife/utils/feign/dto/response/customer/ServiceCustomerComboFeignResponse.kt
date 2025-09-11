package vn.vietlife.utils.feign.dto.response.customer

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class ServiceCustomerComboFeignResponse(
    var id: UUID? = null,
    var customerCode: String? = null,
    var customerName: String? = null,
    var customerGender: String? = null,
    var customerYearOfBirth: Long? = null,
    var customerFullAdd: String? = null,
    var comboName: String? = null,
    var comboCode: String? = null,
    var priceSell: BigDecimal? = null,
    var employeeName: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expiredTime: LocalDateTime? = null,
    var isActive: String? = null,
    var status: String? = null,
)
