package vn.vietlife.authservice.payload.response

class LoginValidateResponse(
    val userId: Long? = null,
    val sites: List<SiteCategoryProjection>,
    val departments: List<DepartmentCategoryProjection>
) {

}

interface SiteDepartmentProjection {
    fun getSiteId(): Long
    fun getSiteCode(): String
    fun getSiteName(): String
    fun getDepartmentId(): Long
    fun getDepartmentCode(): String
    fun getDepartmentName(): String
    fun getDepartmentParentId(): Long?
    fun getDepartmentSiteId(): Long
}

interface SiteCategoryProjection {
    fun getId(): Long
    fun getCode(): String
    fun getName(): String
}

interface DepartmentCategoryProjection {
    fun getId(): Long
    fun getCode(): String
    fun getName(): String
    fun getParentId(): Long?
    fun getSiteId(): Long
}