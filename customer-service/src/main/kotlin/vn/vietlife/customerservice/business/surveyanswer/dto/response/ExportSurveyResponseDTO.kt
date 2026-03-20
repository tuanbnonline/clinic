package vn.vietlife.customerservice.business.surveyanswer.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class ExportSurveyResponseDTO(

    var index: Int = 0,
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = null,
    var orderNum: Int? = null,
    var surveyId: UUID? = null,
    var surveyName: String? = null,
    var patientId: UUID? = null,
    var patientName: String? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var isConfirmed: Boolean? = null,
    var confirmedString: String? = null,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null,
    var submittedAtString: String? = null,
    var lastAnswerAt: LocalDateTime? = null,
    var createdAt: LocalDateTime? = null,
    var createdAtString: String? = null,
)
