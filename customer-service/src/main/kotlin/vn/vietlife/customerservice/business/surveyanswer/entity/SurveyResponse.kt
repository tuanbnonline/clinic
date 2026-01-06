package vn.vietlife.customerservice.business.surveyanswer.entity

import jakarta.persistence.*
import org.hibernate.annotations.ColumnDefault
import org.jetbrains.annotations.NotNull
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "SURVEY_RESPONSE", name = "Phản hồi khảo sát")
@Entity
@Table(schema = "hms", name = "survey_response")
@ErrorCode("SSR")
class SurveyResponse(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @field:NotNull
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    @ColumnDefault(value = "0")
    var orderNum: Int? = 0,
    var surveyId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var isConfirmed: Boolean? = false,
    var customerName: String? = null,
    var phoneNumber: String? = null,
    var submittedAt: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()