package vn.vietlife.registerservice.business.register.dto

import vn.vietlife.registerservice.business.register.entity.Patient
import vn.vietlife.registerservice.business.register.entity.Register
import java.time.LocalDate


data class RegisterResponse(
    var patientCode: String? = null,
    var registerCode: String? = null,
    var fullName: String? = null,
    var gender: String? = null,
    var dateOfBirth: LocalDate? = null,
//    var insNum: LocalDate? = null,
    var registerDate: LocalDate? = null,
    var address: String? = null,
    var createdBy: String? = null,
) {
    constructor(register: Register, patient: Patient, gender: String) : this(
        patientCode = patient.code,
        registerCode = register.code,
        fullName = patient.fullName,
        gender = gender,
        dateOfBirth = patient.dateOfBirth,
        registerDate = register.registerDate,
        address = patient.address,
        createdBy = "Tieesp nhanj"
    )
}