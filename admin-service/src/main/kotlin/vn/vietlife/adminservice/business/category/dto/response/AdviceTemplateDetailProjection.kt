package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime

interface AdviceTemplateDetailProjection {
    fun getSpecialityName(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getUpdatedAt(): LocalDateTime
}