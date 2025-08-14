package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Category}
 */
data class CategoryDTO(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val orderNum: Int? = 0,
    val groupId: UUID? = null,
    val groupCode: String? = null,
    val groupName: String? = null,

    val isDefault: Boolean = false,
    val parentId: UUID? = null,
    val parentName: String? = null,
) : Serializable {
    constructor(c: Category, groupName: String?, parentName: String?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        groupId = c.groupId,
        groupCode = c.groupCode,
        groupName = groupName,
        isDefault = c.isDefault,
        parentId = c.parentId,
        parentName = parentName,
    )
}