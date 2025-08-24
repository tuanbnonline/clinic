package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import java.util.*

data class ExamIcdResponse(
    var isPrimary: Boolean? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
) {
    constructor(icd: ExamIcdEntity) : this(
        isPrimary = icd.isPrimary,
        icdId = icd.icdId,
        icdCode = icd.icdCode,
        icdContent = icd.icdContent,
    )
}