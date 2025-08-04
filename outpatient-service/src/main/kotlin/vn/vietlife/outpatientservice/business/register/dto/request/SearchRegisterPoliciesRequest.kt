package vn.vietlife.outpatientservice.business.register.dto.request

import jakarta.validation.constraints.NotNull

data class SearchRegisterPoliciesRequest(
    @field:NotNull
    val registerId: Long,
)
