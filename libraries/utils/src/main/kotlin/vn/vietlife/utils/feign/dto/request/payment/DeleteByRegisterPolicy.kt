package vn.vietlife.utils.feign.dto.request.payment

import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import java.util.*

data class DeleteByRegisterPolicy(
    var registerId: UUID? = null,
    var discountRefs: List<UUID> = emptyList(),
)

data class DiscountRef(
    var discountRef: UUID,
    var type: RegisterTypePolicy,
)
