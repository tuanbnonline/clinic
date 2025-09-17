package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime
import java.util.*

interface SurveyResponseProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getOrderNum(): Int?
    fun getSurveyId(): UUID?
    fun getSurveyName(): String?
    fun getPatientId(): UUID?
    fun getPatientName(): String?
    fun getRegisterId(): UUID?
    fun getExamId(): UUID?
    fun getIsConfirmed(): Boolean?
    fun getCustomerName(): String?
    fun getPhoneNumber(): String?
    fun getSubmittedAt(): LocalDateTime?
    fun getLastAnswerAt(): LocalDateTime?
}