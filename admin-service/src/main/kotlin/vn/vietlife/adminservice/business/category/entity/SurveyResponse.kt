package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDateTime

@Entity
@Table(name = "sys_survey_response")
@ErrorCode("SSR")
class SurveyResponse(
    var surveyId: Long? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: String? = null,
    var isConfirmed: Boolean? = false,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null,
) : ACategory(), ICategoryCanDelete {
}