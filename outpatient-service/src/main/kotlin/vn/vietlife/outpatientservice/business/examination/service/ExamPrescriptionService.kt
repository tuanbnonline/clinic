package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamPrescriptionsDetailResponse
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import java.util.*

@Service
@Transactional
class ExamPrescriptionService(
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
) {

    fun searchDetail(patientId: UUID, storageId: UUID): ExamPrescriptionResponse {
        val rs = ExamPrescriptionResponse(
            patientId = patientId,
        )
        rs.prescriptions.addAll(examPrescriptionRepository.getPrescriptionNotRelease(patientId, storageId).map {
            ExamPrescriptionsDetailResponse(
                id = it.getPrescriptionId(),
                details = examPrescriptionDetailRepository.findPrescriptionConclusions(it.getPrescriptionId()!!)
            )
        })

        return rs
    }
}