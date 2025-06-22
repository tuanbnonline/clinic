package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import java.time.LocalDate
import java.time.LocalDateTime

data class RegisterVitalSignResponse(
    val pid: String?,
    val registerNumber: String?,
    val patientName: String?,
    val gender: Long?,
    val dateOfBirth: LocalDate?,
    val address: String?,
    val createdDate: LocalDateTime?,
    val receptionistName: String?
) {
    constructor(register: RegisterEntity, patient: PatientEntity) : this(
        pid = patient.code,
        registerNumber = register.code,
        patientName = patient.fullName,
        gender = patient.gender,
        dateOfBirth = patient.dateOfBirth,
        address = patient.fullAddress,
        createdDate = register.createdAt,
        receptionistName = patient.createdBy,
    )
}