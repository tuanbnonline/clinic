package vn.vietlife.utils.feign.dto.response

import java.time.LocalDate
import java.util.*

data class ServiceComboFeignResponse(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val orderNum: Int? = 0,
    var comboTypeId: UUID? = null,
    var comboTypeName: String? = null,
    var protocolId: UUID? = null,
    var protocolName: String? = null,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var activeDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var discountRate: Float? = null,
    var price: Double? = null,
    var priceSell: Double? = null,
    var servicePriceType: UUID? = null,
    var servicePriceTypeName: String? = null,
)
