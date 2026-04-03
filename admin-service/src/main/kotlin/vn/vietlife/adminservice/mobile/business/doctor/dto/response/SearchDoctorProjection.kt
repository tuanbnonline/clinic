package vn.vietlife.adminservice.mobile.business.doctor.dto.response

import java.util.UUID

interface SearchDoctorProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getFullName(): String?
}