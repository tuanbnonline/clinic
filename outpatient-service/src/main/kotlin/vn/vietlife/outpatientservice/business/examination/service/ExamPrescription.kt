package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository

@Service
class ExamPrescription(
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository
) {
    fun getByExamId(examId: Long) = examPrescriptionRepository.findByExamId(examId)

    fun getLatestByExamId(examId: Long) = examPrescriptionRepository.findTop1ByExamIdOrderByCreatedAtDesc(examId)

    fun getPrescriptionDetail(prescriptionId: Long) =
        examPrescriptionDetailRepository.findByPrescriptionId(prescriptionId)
}