package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionDTO
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdDTO
import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamConclusionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository

@Service
class ExamConclusionService(
    private val examConclusionRepository: ExamConclusionRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val objectMapper: ObjectMapper
) {
    fun findByExam(examId: Long): ExamConclusionDTO? {
        val examConclusion = examConclusionRepository.findByExamId(examId) ?: return null
        val idcs = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.DEFINITIVE)
        val conclusion = ExamConclusionDTO(examConclusion, idcs.map { ExamIcdDTO(it) })

        return conclusion
    }

    fun saveConclusion(examId: Long, examConclusionDTO: ExamConclusionDTO): ExamConclusionEntity {
        val examConclusion =
            objectMapper.convertValue(examConclusionDTO, ExamConclusionEntity::class.java) as ExamConclusionEntity
        examConclusion.examId = examId
        examConclusion.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examConclusionDTO.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.DEFINITIVE, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamId(examId)
        examIcdRepository.saveAll(icds)

        return examConclusionRepository.save(examConclusion)
    }
}