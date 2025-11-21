package vn.vietlife.customerservice.business.surveyanswer.dto.projection

import java.time.LocalDateTime
import java.util.*

interface SurveyResponseProjection {
    var id: UUID?
    var code: String?
    var name: String?
    var description: String?
    fun getIsActive(): Boolean?
    var orderNum: Int?
    var surveyId: UUID?
    var surveyName: String?
    var patientId: UUID?
    var patientName: String?
    var registerId: UUID?
    var examId: UUID?
    fun getIsConfirmed(): Boolean?
    var customerName: String?
    var phoneNumber: String?
    var submittedAt: LocalDateTime?
    var lastAnswerAt: LocalDateTime?
}