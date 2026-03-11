package vn.vietlife.pharmaservice.business.pharma.dto.response.pharmatemplate

import java.time.LocalDateTime

data class ExportPharmaTemplateResponseDTO(

    var index: Int? = null,

    var code: String? = null,

    var name: String? = null,

    var type: String? = null,

    var pharmaType: String? = null,

    var isPrivate: Boolean? = null,

    var privateString: String? = null,

    var scope: String? = null,

    var ownerName: String? = null,

    var specialityName: String? = null,

    var note: String? = null,

    var createdBy: String? = null,

    var createdAt: LocalDateTime? = null,

    var createdAtString: String? = null
)