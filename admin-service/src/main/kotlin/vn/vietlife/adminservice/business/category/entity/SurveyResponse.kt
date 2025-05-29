package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "sys_survey_response")
class SurveyResponse(
    var surveyId: Long? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: String? = null,
    var isConfirmed: Boolean? = null,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null,
) : ACategory(), ICategoryCanDelete {
}