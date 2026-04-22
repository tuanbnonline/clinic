package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class ExportServiceCustomerComboDTO(

    var index: Int? = 0,
    var id: UUID? = null,
    var customerCode: String? = null,
    var customerName: String? = null,
    var customerGender: String? = null,
    var customerYearOfBirth: Int? = null,
    var customerFullAdd: String? = null,

    var comboName: String? = null,
    var comboCode: String? = null,

    var priceSell: BigDecimal? = null,
    var priceSellString: String? = null,

    var employeeName: String? = null,

    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expiredTime: LocalDateTime? = null,

    var contractTimeString: String? = null,
    var activeTimeString: String? = null,
    var expiredTimeString: String? = null,

    var isActive: Boolean? = null,
    var activeStatus: String? = null,
    var paymentStatus: String? = null,

    var status: String? = null
)
