package vn.vietlife.outpatientservice.business.examtemplate.dto.request

import java.util.*

data class SearchExamTemplate(
    var keyword: String? = null,
    var owner: UUID? = null,
    var ownerName: String? = null,
    var serviceName: String? = null,
)
