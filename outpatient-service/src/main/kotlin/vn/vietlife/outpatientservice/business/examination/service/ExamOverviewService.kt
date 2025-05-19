package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdDTO
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewDTO
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamOverviewReasonRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamOverviewRepository

@Service
class ExamOverviewService(
    private val examOverviewRepository: ExamOverviewRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val examOverviewReasonRepository: ExamOverviewReasonRepository,
    private val objectMapper: ObjectMapper
) {
    fun findByExam(examId: Long): ExamOverviewDTO? {
        val examOverview = examOverviewRepository.findByExamId(examId) ?: return null
        val overview = ExamOverviewDTO(examOverview)
        val icds = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.PRELIMINARY)
        val reasons = examOverviewReasonRepository.findByExamId(examId)

        overview.icds = icds.map { ExamIcdDTO(it) }
        overview.reasons = reasons.map { it.reasonId!! }

        return overview
    }

    fun saveOverview(examId: Long, examOverviewDTO: ExamOverviewDTO): ExamOverviewEntity {
        val examOverview =
            objectMapper.convertValue(examOverviewDTO, ExamOverviewEntity::class.java) as ExamOverviewEntity
        examOverview.examId = examId
        examOverview.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examOverviewDTO.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.PRELIMINARY, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamId(examId)
        examIcdRepository.saveAll(icds)

        val reasons: List<ExamOverviewReasonEntity> = examOverviewDTO.reasons?.map { reason ->
            ExamOverviewReasonEntity(null, examId, reason)
        } ?: ArrayList()
        examOverviewReasonRepository.deleteByExamId(examId)
        examOverviewReasonRepository.saveAll(reasons)

        return examOverviewRepository.save(examOverview)
    }
}