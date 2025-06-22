package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name="hms_vital_sign")
data class VitalSignEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val regNum: String,
    val patientId: Long,
    val registerId: Long,
    val version: Int,
    val bodyTemp: Double?,
    val heartRate: Int?,
    val respiratoryRate: Int?,
    val bloodPressure: String?,
    val spo2: Int?,
    val painLevel: Int?,
    val glasgowComaScale: Int?,
    val bloodGlucose: Double?,
    val weight: Double?,
    val height: Double?,
    val mbiIndex: Double?,
    val isDeleted: Boolean? = false,
    val isActive: Boolean? = true,
) : BaseEntity()
