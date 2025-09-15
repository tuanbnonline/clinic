package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class RegisterVitalSignResponse(
    val pid: String?,
    val patientId: UUID?,
    val registerId: UUID?,
    val registerNumber: String?,
    val requestType: UUID?,
    val patientName: String?,
    val gender: UUID?,
    val dateOfBirth: LocalDate?,
    val address: String?,
    val createdDate: LocalDateTime?,
    val receptionistName: String?
) {
    constructor(register: RegisterEntity, patient: PatientEntity) : this(
        pid = patient.code,
        patientId = patient.id,
        registerId = register.id,
        registerNumber = register.code,
        requestType = register.requestType,
        patientName = patient.fullName,
        gender = patient.gender,
        dateOfBirth = patient.dateOfBirth,
        address = patient.fullAddress,
        createdDate = register.createdAt,
        receptionistName = patient.createdBy.toString(),
    )
}