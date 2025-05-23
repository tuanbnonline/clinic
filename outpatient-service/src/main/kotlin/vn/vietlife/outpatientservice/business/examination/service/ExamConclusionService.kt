package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ConclusionPrescriptionRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ConclusionPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdDTO
import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamConclusionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository

@Service
class ExamConclusionService(
    private val examConclusionRepository: ExamConclusionRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
    private val objectMapper: ObjectMapper
) {
    fun findByExam(examId: Long): ExamConclusionResponse? {
        val examConclusion = examConclusionRepository.findByExamId(examId) ?: return null
        val idcs = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.DEFINITIVE)
        val conclusion = ExamConclusionResponse(examConclusion, idcs.map { ExamIcdDTO(it) })

        return conclusion
    }

    fun saveConclusion(examId: Long, examConclusionResponse: ExamConclusionResponse): ExamConclusionEntity {
        val examConclusion =
            objectMapper.convertValue(examConclusionResponse, ExamConclusionEntity::class.java) as ExamConclusionEntity
        examConclusion.examId = examId
        examConclusion.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examConclusionResponse.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.DEFINITIVE, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamId(examId)
        examIcdRepository.saveAll(icds)

        return examConclusionRepository.save(examConclusion)
    }

    fun getPrescriptionByExamId(examId: Long): ConclusionPrescriptionResponse? {
        val prescription = examPrescriptionRepository.findByExamId(examId);
        var conclusionPrescription: ConclusionPrescriptionResponse? = null
        if (prescription != null) {
            conclusionPrescription =
                objectMapper.convertValue(prescription, ConclusionPrescriptionResponse::class.java)
            conclusionPrescription.detail =
                examPrescriptionDetailRepository.findByPrescriptionId(conclusionPrescription.id!!)
        }
        return conclusionPrescription
    }

    fun savePrescriptionByExamId(
        examId: Long,
        conclusionPrescriptionRequest: ConclusionPrescriptionRequest
    ) {
        val prescription = examPrescriptionRepository.findByExamId(examId);
        if (prescription == null || prescription.status == ExamPrescriptionStatus.PENDING) {

        }
    }

    fun getPrescriptionDetail(prescriptionId: Long) =
        examPrescriptionDetailRepository.findByPrescriptionId(prescriptionId)
}