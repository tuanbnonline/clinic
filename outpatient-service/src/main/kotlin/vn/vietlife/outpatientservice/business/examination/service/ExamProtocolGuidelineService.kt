package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuideline
import vn.vietlife.outpatientservice.business.examination.repository.ExamProtocolGuidelineRepository

@Service
class ExamProtocolGuidelineService(
    private var examProtocolGuidelineRepository: ExamProtocolGuidelineRepository
) {
    fun getExamProtocolGuideline(examId: Long, protocolId: Long) =
        examProtocolGuidelineRepository.findByExamIdAndProtocolId(examId, protocolId)

    fun saveExamProtocolGuideline(
        examId: Long,
        protocolId: Long,
        examProtocolGuidelineData: ExamProtocolGuideline
    ): ExamProtocolGuideline {
        val existExamProtocolGuideline = examProtocolGuidelineRepository.findByExamIdAndProtocolId(examId, protocolId)

        val examProtocolGuideline = existExamProtocolGuideline?.apply {
            this.employeeId = examProtocolGuidelineData.employeeId
            this.note = examProtocolGuidelineData.note
            this.content = examProtocolGuidelineData.content
        } ?: ExamProtocolGuideline(
            examId = examProtocolGuidelineData.examId,
            protocolId = examProtocolGuidelineData.protocolId,
            guidelineId = examProtocolGuidelineData.guidelineId,
            employeeId = examProtocolGuidelineData.employeeId,
            note = examProtocolGuidelineData.note,
            content = examProtocolGuidelineData.content
        )

        return examProtocolGuidelineRepository.save(examProtocolGuideline)
    }
}