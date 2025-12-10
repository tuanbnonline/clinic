package vn.vietlife.utils.feign.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Category}
 */
data class CategoryFeignResponseDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var orderNum: Int? = 0,
    var groupId: UUID? = null,
    var groupCode: String? = null,
    var isDefault: Boolean = false,
    var parentId: UUID? = null,

    var isOutService: Boolean?= null,
    var serviceGroupId: UUID? = null,
    var typeId: UUID? = null,
) : Serializable