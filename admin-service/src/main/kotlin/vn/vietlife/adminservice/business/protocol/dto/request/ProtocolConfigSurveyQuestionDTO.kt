package vn.vietlife.adminservice.business.protocol.dto.request

import java.util.*

data class ProtocolConfigSurveyQuestionDTO(
    var protocolConfigId: UUID,
    var surveyQuestionId: UUID,
)