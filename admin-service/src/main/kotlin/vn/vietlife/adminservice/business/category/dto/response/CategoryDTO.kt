package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Category}
 */
data class CategoryDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdatedAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val isDeleted: Boolean? = false,
    val orderNum: Int? = 0,
    val groupId: Long? = null,
    val groupCode: String? = null,
    val groupName: String? = null,

    val isDefault: Boolean = false,
    val parentId: Long? = null,
    val parentName: String? = null,
) : Serializable {
    constructor(c: Category, groupName: String?, parentName: String?) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        groupId = c.groupId,
        groupCode = c.groupCode,
        groupName = groupName,
        isDefault = c.isDefault,
        parentId = c.parentId,
        parentName = parentName,
    )
}