package vn.vietlife.outpatientservice.business.register.dto.request

import jakarta.validation.constraints.NotNull
import java.util.*

data class SearchRegisterPoliciesRequest(
    @field:NotNull
    val registerId: UUID,
)
