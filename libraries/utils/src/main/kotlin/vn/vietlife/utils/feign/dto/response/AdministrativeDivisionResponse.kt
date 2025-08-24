package vn.vietlife.utils.feign.dto.response

import java.util.*

data class AdministrativeDivisionResponse(
    var id: UUID? = null,
    var type: Type? = null,
    var code: String? = null,
    var name: String? = null,
    var parentId: UUID? = null,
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
