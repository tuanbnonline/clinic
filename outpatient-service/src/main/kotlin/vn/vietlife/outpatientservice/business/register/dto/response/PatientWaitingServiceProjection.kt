package vn.vietlife.outpatientservice.business.register.dto.response

import java.util.*

interface PatientWaitingServiceProjection {
    fun getServiceId(): UUID?
    fun getDeptName(): String?
    fun getDeptId(): UUID?
    fun getWaitingPatient(): Int?
    fun getTotalPatient(): Int?
}