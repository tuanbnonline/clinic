package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ConclusionPrescriptionDetailProjection
import java.util.*

data class ExamPrescriptionResponse(
    val patientId: UUID,
    val prescriptions: MutableList<ExamPrescriptionsDetailResponse> = mutableListOf(),
)

data class ExamPrescriptionsDetailResponse(
    val id: UUID? = null,
    val details: List<ConclusionPrescriptionDetailProjection> = emptyList(),
)