package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity

data class ExamIcdResponse(
    var isPrimary: Boolean? = null,
    var icdId: Long? = null,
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