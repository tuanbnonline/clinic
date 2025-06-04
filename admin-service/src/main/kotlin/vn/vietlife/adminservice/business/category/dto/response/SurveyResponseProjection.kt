package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDateTime

interface SurveyResponseProjection {
    fun getId(): Long?
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getOrderNum(): Int?
    fun getSurveyId(): Long?
    fun getSurveyName(): String?
    fun getPatientId(): Long?
    fun getPatientName(): String?
    fun getRegisterId(): Long?
    fun getExamId(): String?
    fun getIsConfirmed(): Boolean?
    fun getCustomerName(): String?
    fun getPhoneNumber(): String?
    fun getSubmittedAt(): LocalDateTime?
}