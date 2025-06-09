package vn.vietlife.outpatientservice.business.examination.service

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.examination.entity.ExamProtocolDetail
import vn.vietlife.outpatientservice.business.examination.repository.ExamProtocolDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamProtocolRepository

@Service
class ExamProtocolService(
    private val examProtocolRepository: ExamProtocolRepository,
    private var examProtocolDetailRepository: ExamProtocolDetailRepository
) {
    fun getExamProtocolDetails(examId: Long, protocolId: Long) =
        examProtocolDetailRepository.findByExamIdAndProtocolId(examId, protocolId)

    fun saveExamProtocolDetails(
        examId: Long,
        protocolId: Long,
        examProtocolDetails: List<ExamProtocolDetail>
    ): List<ExamProtocolDetail> {
        val existExamProtocolDetails = examProtocolDetailRepository.findByExamIdAndProtocolId(examId, protocolId)
        examProtocolDetailRepository.deleteAll(existExamProtocolDetails)

        examProtocolDetails.forEach {
            it.examId = examId
            it.protocolId = protocolId
        }

        return examProtocolDetailRepository.saveAll(examProtocolDetails)
    }
}