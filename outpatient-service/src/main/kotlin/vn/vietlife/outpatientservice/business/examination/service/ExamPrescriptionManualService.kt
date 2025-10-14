package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionManualDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionManualEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionManualDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionManualRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class ExamPrescriptionManualService(
    private val examPrescriptionManualRepository: ExamPrescriptionManualRepository,
    private val examPrescriptionManualDetailRepository: ExamPrescriptionManualDetailRepository,
    private val requestUtils: RequestUtils
) {
    fun findPrescriptionByExamId(examId: UUID) = examPrescriptionManualRepository.findByExamId(examId)
    fun findPrescriptionManualDetailByExamId(examId: UUID) = examPrescriptionManualDetailRepository.findByExamId(examId)

    @Transactional
    fun savePrescriptionManualDetail(
        examId: UUID,
        examPrescriptionDetail: ExamPrescriptionManualDetailEntity
    ): ExamPrescriptionManualDetailEntity {
        examPrescriptionDetail.examId = examId
        var examPrescriptionManual = examPrescriptionManualRepository.findByExamId(examId)

        if (examPrescriptionManual == null) {
            examPrescriptionManual = examPrescriptionManualRepository.save(
                ExamPrescriptionManualEntity(
                    examPrescriptionDetail.examId,
                    requestUtils.getEmployeeId()
                )
            )
            examPrescriptionDetail.prescriptionManualId = examPrescriptionManual.id
        }

        return examPrescriptionManualDetailRepository.save(examPrescriptionDetail)
    }

    @Transactional
    fun deletePrescriptionManualDetail(examPrescriptionDetailId: UUID) =
        examPrescriptionManualDetailRepository.deleteById(examPrescriptionDetailId)
}