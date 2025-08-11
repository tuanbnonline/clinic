package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "hms_vital_sign")
data class VitalSignEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID?,
    val regNum: String,
    val patientId: UUID,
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
