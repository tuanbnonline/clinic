package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.ConclusionPrescriptionDetailProjection

data class ExamPrescriptionResponse(
    val patientId: Long,
    val prescriptions: MutableList<ExamPrescriptionsResponse> = mutableListOf(),
)

data class ExamPrescriptionsResponse(
    val id: Long? = null,
    val details: List<ConclusionPrescriptionDetailProjection> = emptyList(),
)