package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuideline
import vn.vietlife.outpatientservice.business.examination.repository.ExamProtocolGuidelineRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class ExamProtocolGuidelineService(
    private val examProtocolGuidelineRepository: ExamProtocolGuidelineRepository,
    private val requestUtils: RequestUtils
) {
    fun getExamProtocolGuideline(examId: UUID, protocolId: UUID) =
        examProtocolGuidelineRepository.findByExamIdAndProtocolId(examId, protocolId)

    fun saveExamProtocolGuideline(
        examId: UUID,
        protocolId: UUID,
        examProtocolGuidelineData: ExamProtocolGuideline
    ): ExamProtocolGuideline {
        val existExamProtocolGuideline = examProtocolGuidelineRepository.findByExamIdAndProtocolId(examId, protocolId)

        val examProtocolGuideline = existExamProtocolGuideline?.apply {
            this.employeeId = requestUtils.getEmployeeId()
            this.note = examProtocolGuidelineData.note
            this.content = examProtocolGuidelineData.content
            this.guidelineId = examProtocolGuidelineData.guidelineId
        } ?: ExamProtocolGuideline(
            examId = examProtocolGuidelineData.examId,
            protocolId = examProtocolGuidelineData.protocolId,
            guidelineId = examProtocolGuidelineData.guidelineId,
            employeeId = requestUtils.getEmployeeId(),
            note = examProtocolGuidelineData.note,
            content = examProtocolGuidelineData.content
        )

        return examProtocolGuidelineRepository.save(examProtocolGuideline)
    }
}