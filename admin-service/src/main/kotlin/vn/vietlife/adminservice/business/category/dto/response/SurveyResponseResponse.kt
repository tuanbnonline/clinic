package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.SurveyResponse
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.SurveyResponse}
 */
data class SurveyResponseResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var surveyId: Long? = null,
    var surveyName: String? = null,
    var patientId: Long? = null,
    var patientName: String? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var isConfirmed: Boolean? = false,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null
) : Serializable {
    constructor(sr: SurveyResponse, surveyName: String? = null, patientName: String?) : this(
        createdAt = sr.createdAt,
        createdBy = sr.createdBy,
        lastUpdatedAt = sr.lastUpdatedAt,
        lastUpdatedBy = sr.lastUpdatedBy,
        id = sr.id,
        code = sr.code,
        name = sr.name,
        description = sr.description,
        isActive = sr.isActive,
        isDeleted = sr.isDeleted,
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