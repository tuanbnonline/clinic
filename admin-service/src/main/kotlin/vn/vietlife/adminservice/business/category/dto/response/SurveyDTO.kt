package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Survey
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Survey}
 */
data class SurveyDTO(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val orderNum: Int? = 0,
    val surveyTypeId: UUID? = null,
    val surveyTypeName: String? = null,
) : Serializable {
    constructor(c: Survey, surveyTypeName: String?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        surveyTypeId = c.surveyTypeId,
        surveyTypeName = surveyTypeName,
    )
}