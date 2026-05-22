package vn.vietlife.adminservice.business.category.dto.response

import java.util.UUID

interface EmployeePartnerOrgProjection {

    fun getId(): UUID?
    fun getPartnerId(): UUID?
    fun getHospitalName(): String?
    fun getProvinceName(): String?
}