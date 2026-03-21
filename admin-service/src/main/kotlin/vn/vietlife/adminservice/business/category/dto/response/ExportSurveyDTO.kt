package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class ExportSurveyDTO(

    var index: Int? = 0, 
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = null,
    var activeString: String? = null,
    var orderNum: Int? = null,

    var surveyTypeId: UUID? = null,
    var surveyTypeName: String? = null,

    var createdAt: LocalDateTime? = null,
    var createdAtString: String? = null,
    var empCreatedId: UUID? = null,
    var empCreatedName: String? = null
)
