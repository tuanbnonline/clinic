package vn.vietlife.outpatientservice.business.examtemplate.dto.response

import java.time.LocalDate
import java.util.UUID

data class ExamTemplateResponseDTO(

    var index: Int? = 0,
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var serviceId: UUID? = null,
    var serviceName: String? = null,
    var owner: UUID? = null,
    var ownerName: String? = null,
    var isPublic: Boolean? = null,
    var publicString: String? = null,
    var note: String? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,
    var createdAt: LocalDate? = null,
    var createdAtString: String? = null,
    var createdBy: UUID? = null,
    var createdByName: String? = null
)
