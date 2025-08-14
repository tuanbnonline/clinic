package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import java.time.LocalDateTime
import java.util.*

data class OutpatientVisitDTO(
    val registerCode: String? = "",
    val patientId: UUID? = null,
    val pid: String? = "",
    val fullName: String? = "",
    val genderId: UUID? = null,
    val genderName: String? = "",
    val phoneNumber: String? = "",
    val address: String? = "",
    val citizenId: String? = "",
    val priority: Boolean? = null,
    val priorityId: UUID? = null,
    val priorityName: String? = "",
    val diagnosis: String? = "",
    val treatmentPlanId: UUID? = null,
    val treatmentPlanName: String? = "",
    val examinationStatus: ExaminationStatus? = null,
    val serviceId: UUID? = null,
    val serviceName: String? = "",
    val doctorId: UUID? = null,
    val doctorName: String? = "",
    val createdAt: LocalDateTime? = null
) {
    constructor(
        patientEntity: PatientEntity,
        registerEntity: RegisterEntity,
        registerServiceEntity: vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
    ) : this(
        registerEntity.code,
        patientEntity.id,
        patientEntity.code,
        patientEntity.fullName,
        patientEntity.gender,
        "",
        patientEntity.phoneNumber,
        patientEntity.fullAddress,
        patientEntity.idNum,
        registerEntity.prioritize,
        registerEntity.priorityType,
        "",
        "",
        null,
        "",
        registerEntity.status,
        registerServiceEntity.serviceId,
        "",
        null,
        "",
        registerEntity.createdAt
    )
}