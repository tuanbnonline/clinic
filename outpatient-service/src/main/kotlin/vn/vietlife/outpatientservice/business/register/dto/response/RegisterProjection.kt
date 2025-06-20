package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate


interface RegisterProjection {

    fun getId(): Long?

    fun getPatientCode(): String? = null
    fun getRegisterCode(): String? = null
    fun getFullName(): String? = null
    fun getGender(): String? = null
    fun getDateOfBirth(): LocalDate? = null
    fun getRegisterDate(): LocalDate? = null
    fun getAddress(): String? = null
    fun getFullAddress(): String? = null
    fun getCreatedBy(): String? = null
}
//    constructor(register: Register, patient: Patient, gender: String) : this(
//        patientCode = patient.code,
//        registerCode = register.code,
//        fullName = patient.fullName,
//        gender = gender,
//        dateOfBirth = patient.dateOfBirth,
//        registerDate = register.registerDate,
//        address = patient.address,
//        createdBy = "Tieesp nhanj"
//    )
