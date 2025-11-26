package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.util.UUID

data class UpdateRegisterOrderRequest(
    val registerOrderId: UUID?,
    val userAdditional: UUID?,
    val specialityAdditional: UUID?,
)