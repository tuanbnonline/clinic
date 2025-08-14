package vn.vietlife.authservice.payload.response

import java.util.*

class LoginValidateResponse(
    val userId: UUID? = null,
    val sites: List<SiteCategoryProjection>,
    val departments: List<DepartmentCategoryProjection>
) {

}

interface SiteDepartmentProjection {
    fun getSiteId(): UUID
    fun getSiteCode(): String
    fun getSiteName(): String
    fun getDepartmentId(): UUID
    fun getDepartmentCode(): String
    fun getDepartmentName(): String
    fun getDepartmentParentId(): UUID?
    fun getDepartmentSiteId(): UUID
}

interface SiteCategoryProjection {
    fun getId(): UUID
    fun getCode(): String
    fun getName(): String
}

interface DepartmentCategoryProjection {
    fun getId(): UUID
    fun getCode(): String
    fun getName(): String
    fun getParentId(): UUID?
    fun getSiteId(): UUID
}