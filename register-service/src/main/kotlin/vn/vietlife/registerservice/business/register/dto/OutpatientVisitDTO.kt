package vn.vietlife.registerservice.business.register.dto

import vn.vietlife.registerservice.business.register.constants.ExaminationStatus
import vn.vietlife.registerservice.business.register.entity.PatientEntity
import vn.vietlife.registerservice.business.register.entity.RegisterEntity
import vn.vietlife.registerservice.business.register.entity.RegisterServiceEntity
import java.time.LocalDateTime

data class OutpatientVisitDTO(
    val areaId: Long? = null,
    val areaName: String? = "",
    val patientId: Long? = null,
    val pid: String? = "",
    val fullName: String? = "",
    val genderId: Long? = null,
    val genderName: String? = "",
    val address: String? = "",
    val citizenId: String? = "",
    val priority: Boolean? = null,
    val priorityId: Long? = null,
    val priorityName: String? = "",
    val diagnosis: String? = "",
    val treatmentPlanId: Long? = null,
    val treatmentPlanName: String? = "",
    val examinationStatus: ExaminationStatus? = null,
    val serviceId: Long? = null,
    val serviceName: String? = "",
    val doctorId: Long? = null,
    val doctorName: String? = "",
    val createdAt: LocalDateTime? = null
) {
    constructor(
        patientEntity: PatientEntity,
        registerEntity: RegisterEntity,
        registerServiceEntity: RegisterServiceEntity
    ) : this(
        0L,
        "",
        patientEntity.id,
        patientEntity.code,
        patientEntity.fullName,
        patientEntity.gender,
        "",
        patientEntity.fullAddress,
        patientEntity.idNum,
        registerEntity.prioritize,
        registerEntity.priorityType,
        "",
        "",
        0L,
        "",
        registerEntity.status,
        registerServiceEntity.servicesId,
        "",
        0L,
        "",
        registerEntity.createAt
    )
}