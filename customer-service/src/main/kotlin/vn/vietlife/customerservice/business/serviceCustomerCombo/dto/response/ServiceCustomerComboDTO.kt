package vn.vietlife.customerservice.business.servicecustomercombo.dto.response

import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class ServiceCustomerComboDTO(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var comboId: UUID? = null,
    var customerId: UUID? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var employeeId: UUID? = null,
    var note: String? = null,
    var isActive: Boolean? = true,

    var serviceComboDetails: List<ServiceCustomerComboDetailDTO>? = null
) : Serializable
