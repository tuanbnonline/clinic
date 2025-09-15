package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamOverviewReasonRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamOverviewRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.util.*

@Service
class ExamOverviewService(
    private val examRepository: ExamRepository,
    private val examOverviewRepository: ExamOverviewRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val examOverviewReasonRepository: ExamOverviewReasonRepository,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
    private val objectMapper: ObjectMapper
) {
    fun findByExam(examId: UUID): ExamOverviewResponse? {
        val examOverview = examOverviewRepository.findByExamId(examId) ?: return null
        val icds = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.PRELIMINARY)
        val reasons = examOverviewReasonRepository.findByExamId(examId)

        val overview =
            ExamOverviewResponse(examOverview, icds.map { ExamIcdResponse(it) }, reasons.map { it.reasonId!! })

        return overview
    }

    fun saveOverview(examId: UUID, examOverviewResponse: ExamOverviewResponse): ExamOverviewEntity {
        val examOverview =
            objectMapper.convertValue(examOverviewResponse, ExamOverviewEntity::class.java) as ExamOverviewEntity
        examOverview.examId = examId
        examOverview.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examOverviewResponse.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.PRELIMINARY, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamId(examId)
        examIcdRepository.saveAll(icds)

        val reasons: List<ExamOverviewReasonEntity> = examOverviewResponse.reasons?.map { reason ->
            ExamOverviewReasonEntity(null, examId, reason)
        } ?: ArrayList()
        examOverviewReasonRepository.deleteByExamId(examId)
        examOverviewReasonRepository.saveAll(reasons)

        return examOverviewRepository.save(examOverview)
    }
}