package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime
import java.util.UUID

interface AdviceTemplateSearchProjection {
    fun getAdviceTemplateId(): UUID?
    fun getSpecialityName(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getUpdatedAt(): LocalDateTime
}