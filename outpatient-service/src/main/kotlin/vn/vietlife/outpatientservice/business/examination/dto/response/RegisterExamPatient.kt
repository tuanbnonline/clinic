package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import java.time.LocalDate

data class RegisterExamPatient(
    val registerId: Long?,
    val registerCode: String?,
    val registerType: Long?,
    val examId: Long?,
    val examNumber: String?,
    val patientId: Long?,
    val patientName: String?,
    val patientGenderId: Long?,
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