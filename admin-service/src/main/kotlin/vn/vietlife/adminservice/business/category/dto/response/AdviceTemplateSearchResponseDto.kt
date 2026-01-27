package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class AdviceTemplateSearchResponseDto(
    val adviceTemplateId: UUID?,
    val specialityName: String?,
    val createdAt: LocalDateTime?,
    val updatedAt: LocalDateTime?
)