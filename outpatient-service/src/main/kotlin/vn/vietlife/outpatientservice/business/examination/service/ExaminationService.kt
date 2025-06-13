package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository

@Service
class ExaminationService(
    private val examPrescriptionRepository: ExamPrescriptionRepository
) {
    fun getPrescriptionHistories(patientId: Long) = examPrescriptionRepository.getPrescriptionHistory(patientId)
}