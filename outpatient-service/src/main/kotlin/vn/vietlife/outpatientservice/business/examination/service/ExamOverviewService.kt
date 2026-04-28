package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamOverviewResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamOverviewReasonRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamOverviewRepository
import vn.vietlife.outpatientservice.business.register.service.RegisterService
import vn.vietlife.utils.abac.AbacCheck
import vn.vietlife.utils.feign.common.AdminClient
import java.util.*

@Service
class ExamOverviewService(
    private val examOverviewRepository: ExamOverviewRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val examOverviewReasonRepository: ExamOverviewReasonRepository,
    private val adminClient: AdminClient,
    private val examService: ExamService,
    private val registerService: RegisterService,
    private val objectMapper: ObjectMapper
) {
    fun findByExam(examId: UUID): ExamOverviewResponse? {
        val exam = examService.findById(examId)
        val register = registerService.findById(exam.registerId!!)

        var examOverview = examOverviewRepository.findByExamId(examId)
        val latestPastMedicalHistory = examOverviewRepository.findLatestPastMedicalHistoryByPatientId(register.patientId!!)
        if (examOverview == null) {
           examOverview = ExamOverviewEntity(preliminaryDiagnosis = register.diagnosis, pastMedicalHistory = latestPastMedicalHistory)
        }

        val icds = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.PRELIMINARY)
        val reasons = examOverviewReasonRepository.findByExamId(examId)

        val overview =
            ExamOverviewResponse(examOverview, icds.map { ExamIcdResponse(it) }, reasons)

        return overview
    }

    @AbacCheck(ExamEntity::class, Action.EDIT, idPath = "id")
    fun saveOverview(examId: UUID, examOverviewResponse: ExamOverviewResponse): ExamOverviewEntity {
        val examOverview =
            objectMapper.convertValue(examOverviewResponse, ExamOverviewEntity::class.java) as ExamOverviewEntity
        examOverview.examId = examId
        examOverview.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examOverviewResponse.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.PRELIMINARY, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamIdAndType(examId, ExamIcdType.PRELIMINARY)
        examIcdRepository.saveAll(icds)

        val reasons: List<ExamOverviewReasonEntity> = examOverviewResponse.reasons?.map { reason ->
            ExamOverviewReasonEntity(null, examId, reason.id)
        } ?: ArrayList()
        examOverviewReasonRepository.deleteByExamId(examId)
        examOverviewReasonRepository.saveAll(reasons)

        if (!examOverviewResponse.reasonOther.isNullOrEmpty()) {
            adminClient.saveCommonCategory(
                "EXAM_REASON", mapOf(
                    "name" to examOverviewResponse.reasonOther!!
                )
            )
        }


        return examOverviewRepository.save(examOverview)
    }
}