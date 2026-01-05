package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@ResourceDef(code = "CATEGORY", name = "Danh mục")
@Entity
@Table(schema = "system", name = "sys_category")
@ErrorCode("CAT")
class Category(
    var groupId: UUID? = null,
    var groupCode: String? = null,
    var isDefault: Boolean = false,
    var parentId: UUID? = null,
) : ACategory(), ICategoryCanDelete