package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "VITAL_SIGN", name = "Sinh hiệu")
@Entity
@Table(schema = "hms", name = "vital_sign")
data class VitalSignEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    var regNum: String?,
    var patientId: UUID?,
    val registerId: UUID,
    var version: Int?,
    val bodyTemp: Double?,
    val heartRate: Int?,
    val respiratoryRate: Int?,
    val bloodPressure: String?,
    val spo2: Int?,
    val pulse: Int?,
    val painLevel: Int?,
    val glasgowComaScale: Int?,
    val bloodGlucose: Double?,
    val weight: Double?,
    val height: Double?,
    val bmiIndex: Double?,
    var isDeleted: Boolean? = false,
    val isActive: Boolean? = true,
) : BaseEntity()
