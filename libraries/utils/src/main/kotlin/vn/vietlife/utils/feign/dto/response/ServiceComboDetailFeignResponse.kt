package vn.vietlife.utils.feign.dto.response

data class ServiceComboDetailFeignResponse(
    val id: Long? = null,
    val description: String? = null,
    val orderNum: Int? = 0,
    var comboId: Long? = null,
    var serviceId: Long? = null,
    var priceTypeId: Long? = null,
    var priceBasic: Double? = null,
    var priceCombo: Double? = null,
    var quantity: Int? = null,
    var discountRate: Double? = null,
    var discountValue: Double? = null,

    var serviceName: String? = null,
    var serviceCode: String? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupName: String? = null,
)
