package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ExamReasonProjection
import java.util.*

data class ExamReasonResponse(
    val id: UUID,
    val code: String?,
    val name: String?
) {
    constructor(examReasonProjection: ExamReasonProjection) : this(
        id = examReasonProjection.id,
        code = examReasonProjection.code,
        name = examReasonProjection.name
    )
}