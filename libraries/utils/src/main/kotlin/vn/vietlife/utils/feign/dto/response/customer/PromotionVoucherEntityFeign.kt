package vn.vietlife.utils.feign.dto.response.customer

import java.util.*

data class PromotionVoucherEntityFeign(
    var id: UUID? = null,
    var programId: UUID? = null,
    var voucherId: UUID? = null,
) {
}