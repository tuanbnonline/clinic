package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "PATIENT_INSURANCE", name = "Bảo hiểm bệnh nhân")
@Entity
@Table(schema = "hms", name = "patient_insurance")
class PatientInsuranceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var registerDate: LocalDateTime? = null,
    var brand: UUID? = null,
    var number: String? = null,
    var expiredDate: LocalDate? = null,
    var coverageLimit: Double? = null,
    var accepted: Boolean? = false,
    var locked: Boolean? = false,
    var paid: Boolean? = false,
) : BaseEntity()
