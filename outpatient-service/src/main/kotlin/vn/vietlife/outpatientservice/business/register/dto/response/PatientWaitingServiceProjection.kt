package vn.vietlife.outpatientservice.business.register.dto.response

interface PatientWaitingServiceProjection {
    fun getDeptName(): String?
    fun getDeptId(): Long?
    fun getWaitingPatient(): Int?
    fun getTotalPatient(): Int?
}