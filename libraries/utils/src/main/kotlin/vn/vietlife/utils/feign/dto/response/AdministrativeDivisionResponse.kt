package vn.vietlife.utils.feign.dto.response

data class AdministrativeDivisionResponse(
    var id: Long? = null,
    var type: Type? = null,
    var code: String? = null,
    var name: String? = null,
    var parentId: Long? = null,
    var shortName: String? = null,
    var fullName: String? = null,
    var path: String? = null,
    var isActive: Boolean = false,
    var isDeleted: Boolean = false,
)

enum class Type {
    PROVINCE,
    DISTRICT,
    WARD,
}
