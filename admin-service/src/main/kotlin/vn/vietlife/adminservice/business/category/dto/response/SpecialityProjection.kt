package vn.vietlife.adminservice.business.category.dto.response

import java.util.UUID

interface SpecialityProjection {
    fun getSpecialityId(): UUID?
    fun getSpecialityName(): String?
}