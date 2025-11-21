package vn.vietlife.utils.feign.dto.request.payment

import java.util.*

data class DeleteByRegisterPolicy(
    var registerId: UUID? = null,
    var discountRefs: List<UUID> = emptyList(),
)
