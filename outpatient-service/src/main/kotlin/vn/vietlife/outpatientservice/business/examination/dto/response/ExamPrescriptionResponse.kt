package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.ConclusionPrescriptionDetailProjection

data class ExamPrescriptionResponse(
    val patientId: Long,
    val prescriptions: MutableList<ExamPrescriptionsDetailResponse> = mutableListOf(),
)

data class ExamPrescriptionsDetailResponse(
    val id: Long? = null,
    val details: List<ConclusionPrescriptionDetailProjection> = emptyList(),
)