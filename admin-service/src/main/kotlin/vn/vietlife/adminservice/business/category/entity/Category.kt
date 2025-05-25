package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.exception.ErrorCode

@Entity
@Table(name = "sys_category")
@ErrorCode("CAT")
class Category(
    var groupId: Long? = null,
    var groupCode: String? = null,
    var isDefault: Boolean = false,
    var parentId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}