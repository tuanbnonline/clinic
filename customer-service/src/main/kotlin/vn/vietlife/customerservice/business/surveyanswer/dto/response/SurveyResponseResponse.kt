package vn.vietlife.customerservice.business.surveyanswer.dto.response

import vn.vietlife.customerservice.business.surveyanswer.entity.SurveyResponse
import java.io.Serializable
import java.time.LocalDateTime
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.SurveyResponse}
 */
data class SurveyResponseResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var surveyId: UUID? = null,
    var surveyName: String? = null,
    var patientId: UUID? = null,
    var patientName: String? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var isConfirmed: Boolean? = false,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null
) : Serializable {
    constructor(sr: SurveyResponse, surveyName: String? = null, patientName: String?) : this(
        id = sr.id,
        code = sr.code,
        name = sr.name,
        description = sr.description,
        isActive = sr.isActive,
        orderNum = sr.orderNum,
        surveyId = sr.surveyId,
        surveyName = surveyName,
        patientId = sr.patientId,
        patientName = patientName,
        registerId = sr.registerId,
        examId = sr.examId,
        isConfirmed = sr.isConfirmed,
        customerName = sr.customerName,
        phoneNumber = sr.phoneNumber,
        submittedAt = sr.submittedAt,
    )
}