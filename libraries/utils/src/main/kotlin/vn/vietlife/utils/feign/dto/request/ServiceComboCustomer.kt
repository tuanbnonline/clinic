package vn.vietlife.utils.feign.dto.request

import java.util.UUID

data class ComboServiceCustomerUpdateUsageCountFeign (
    var comboId: UUID?,
    var sId: UUID?,
)