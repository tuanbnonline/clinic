package vn.vietlife.utils.feign.dto.response

import java.util.*

data class ServiceComboDetailFeignResponse(
    val id: UUID? = null,
    val description: String? = null,
    val orderNum: Int? = 0,
    var comboId: UUID? = null,
    var serviceId: UUID? = null,
    var priceTypeId: UUID? = null,
    var priceBasic: Double? = null,
    var priceCombo: Double? = null,
    var quantity: Int? = null,
    var discountRate: Double? = null,
    var discountValue: Double? = null,

    var serviceName: String? = null,
    var serviceCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
)
