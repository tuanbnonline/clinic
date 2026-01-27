package vn.vietlife.adminservice.business.category.dto.request

import java.util.UUID

data class AdviceTemplateCreateUpdateRequestDTO(
    val specialityId: UUID? = null,
    val advice: String? = null,
)
