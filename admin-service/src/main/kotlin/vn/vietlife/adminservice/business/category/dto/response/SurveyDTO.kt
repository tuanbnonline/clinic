package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Survey
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Survey}
 */
data class SurveyDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdatedAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val isDeleted: Boolean? = false,
    val orderNum: Int? = 0,
    val surveyTypeId: Long? = null,
    val surveyTypeName: String? = null,
) : Serializable {
    constructor(c: Survey, surveyTypeName: String?) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        surveyTypeId = c.surveyTypeId,
        surveyTypeName = surveyTypeName,
    )
}