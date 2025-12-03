package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolGuidelineEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamProtocolGuidelineRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class ExamProtocolGuidelineService(
    private val examProtocolGuidelineRepository: ExamProtocolGuidelineRepository,
    private val requestUtils: RequestUtils
) {
    fun getExamProtocolGuideline(examId: UUID, protocolId: UUID) =
        examProtocolGuidelineRepository.findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(examId, protocolId)

    fun saveExamProtocolGuideline(
        examId: UUID,
        protocolId: UUID,
        examProtocolGuidelineData: ExamProtocolGuidelineEntity
    ): ExamProtocolGuidelineEntity {
        val existExamProtocolGuideline = examProtocolGuidelineRepository.findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(examId, protocolId)
        existExamProtocolGuideline?.let {
            it.isDeleted = true
            examProtocolGuidelineRepository.save(it)
        }

        val examProtocolGuideline = ExamProtocolGuidelineEntity(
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