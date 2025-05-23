package vn.vietlife.customerservice.business.service_customer_combo.dto.response

import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

data class ServiceCustomerComboDTO(
    var id: Long? = null,
    var siteId: Long? = null,
    var comboId: Long? = null,
    var customerId: Long? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var employeeId: Long? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,

    var serviceComboDetails: List<ServiceCustomerComboDetailDTO>? = null
) : Serializable
