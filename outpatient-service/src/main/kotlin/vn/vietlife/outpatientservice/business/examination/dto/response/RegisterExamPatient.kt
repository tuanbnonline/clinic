package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import java.time.LocalDate
import java.util.*

data class RegisterExamPatient(
    val registerId: UUID?,
    val registerCode: String?,
    val registerType: Long?,
    val examId: UUID?,
    val examNumber: String?,
    val patientId: UUID?,
    val patientName: String?,
    val patientGenderId: UUID?,
    var patientGender: String?,
    val patientBirthDate: LocalDate?,
    val patientBirthYear: Int?,
    val patientAddress: String?,
) {
    constructor(register: RegisterEntity, exam: ExamEntity, patient: PatientEntity) : this(
        registerId = register.id,
        registerCode = register.code,
        registerType = register.registerType,
        examId = exam.id,
        examNumber = exam.examNumber,
        patientId = patient.id,
        patientName = patient.fullName,
        patientGenderId = patient.gender,
        patientGender = "",
        patientBirthDate = patient.dateOfBirth,
        patientBirthYear = patient.yearOfBirth,
        patientAddress = patient.fullAddress,
    )
}