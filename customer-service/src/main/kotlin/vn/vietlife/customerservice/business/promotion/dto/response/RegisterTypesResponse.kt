package vn.vietlife.customerservice.business.promotion.dto.response

import java.util.*

data class RegisterTypesResponse(
    var registerType: UUID?,
    var priceType: UUID?,
    var registerTypeName: String?,
    var priceTypeName: String?,
)
