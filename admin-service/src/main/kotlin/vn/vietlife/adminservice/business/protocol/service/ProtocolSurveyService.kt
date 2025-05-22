package vn.vietlife.adminservice.business.protocol.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.protocol.dto.request.ProtocolConfigSurveyQuestionDTO
import vn.vietlife.adminservice.business.protocol.entity.ProtocolSurvey
import vn.vietlife.adminservice.business.protocol.repository.ProtocolSurveyRepository
import java.time.LocalDateTime

@Service
class ProtocolSurveyService(
    private val protocolSurveyRepository: ProtocolSurveyRepository,
) {
    fun saveConfigQuestion(
        protocolId: Long,
        surveyId: Long,
        protocolConfigSurveyQuestions: List<ProtocolConfigSurveyQuestionDTO>
    ) {
        val mapConfQuestion = protocolConfigSurveyQuestions.map {
            ProtocolSurvey(protocolId, surveyId, it.protocolConfigId, it.surveyQuestionId)
        }

        val protocolSurveyConfigs = getByProtocolSurvey(protocolId)
        protocolSurveyConfigs.forEach {
            it.isDeleted = true
            it.lastUpdatedAt = LocalDateTime.now()
        }
        protocolSurveyRepository.saveAll(protocolSurveyConfigs)

        protocolSurveyRepository.saveAll(mapConfQuestion)
    }

    fun getByProtocolSurvey(protocolId: Long) =
        protocolSurveyRepository.findByProtocolIdAndIsDeletedFalse(protocolId)
}