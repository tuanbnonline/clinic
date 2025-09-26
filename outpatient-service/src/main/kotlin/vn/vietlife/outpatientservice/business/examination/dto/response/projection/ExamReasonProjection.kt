package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.util.*

interface ExamReasonProjection {
    val id: UUID
    val code: String?
    val name: String?
}