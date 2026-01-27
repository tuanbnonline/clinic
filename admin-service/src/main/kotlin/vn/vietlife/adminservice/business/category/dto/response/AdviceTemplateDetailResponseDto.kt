package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime

data class AdviceTemplateDetailResponseDto(
    val specialityName: String?,
    val createdAt: LocalDateTime?,
    val updatedAt: LocalDateTime?
)