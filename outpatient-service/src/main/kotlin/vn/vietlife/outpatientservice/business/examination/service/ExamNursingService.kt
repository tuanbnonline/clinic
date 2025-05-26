package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.repository.ExamNursingDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamNursingPrescriptionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamNursingRepository

@Service
class ExamNursingService(
    val examNursingRepository: ExamNursingRepository,
    val examNursingDetailRepository: ExamNursingDetailRepository,
    val examNursingPrescriptionRepository: ExamNursingPrescriptionRepository
) {
    fun getNursing(examId: Long) = examNursingRepository.findByExamId(examId)

    fun getNursingDetail(nursingId: Long) = examNursingDetailRepository.findByExamNursingId(nursingId)

    fun getNursingPrescription(detailId: Long) = examNursingPrescriptionRepository.findByExamNursingDetailId(detailId)
}