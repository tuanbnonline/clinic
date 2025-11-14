package vn.vietlife.reportservice.customerlookup.survey.dto.response

import java.time.LocalDateTime

interface CustomerSurveyProjection {
    fun getSurveyCode(): String?
    fun getSurveyName(): String?
    fun getSurveyTypeName(): String?
    fun getSubmittedAt(): LocalDateTime?
    fun getRegisterCode(): String?
}