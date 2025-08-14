package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "sys_survey_response")
@ErrorCode("SSR")
class SurveyResponse(
    var surveyId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var isConfirmed: Boolean? = false,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null,
) : ACategory(), ICategoryCanDelete {
}