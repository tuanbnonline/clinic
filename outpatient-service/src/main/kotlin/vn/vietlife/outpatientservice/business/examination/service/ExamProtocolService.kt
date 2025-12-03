package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetailEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamProtocolDetailRepository
import java.util.*

@Service
class ExamProtocolService(
    private var examProtocolDetailRepository: ExamProtocolDetailRepository
) {
    fun getExamProtocolDetails(examId: UUID, protocolId: UUID) =
        examProtocolDetailRepository.findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(examId, protocolId)

    fun saveExamProtocolDetails(
        examId: UUID,
        protocolId: UUID,
        examProtocolDetails: List<ExamProtocolDetailEntity>
    ): List<ExamProtocolDetailEntity> {
        val existExamProtocolDetails = examProtocolDetailRepository.findByExamIdAndProtocolIdAndIsActiveTrueAndIsDeletedFalse(examId, protocolId)
        existExamProtocolDetails.forEach {
            it.isDeleted = true
        }
        examProtocolDetailRepository.saveAll(existExamProtocolDetails)

        examProtocolDetails.forEach {
            it.examId = examId
            it.protocolId = protocolId
        }

        return examProtocolDetailRepository.saveAll(examProtocolDetails)
    }
}