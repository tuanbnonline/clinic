package vn.vietlife.adminservice.business.category.entity

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@JsonIgnoreProperties(
    value = [
        "createdAt",
        "createdBy",
        "lastUpdatedAt",
        "lastUpdatedBy"
    ]
)
@ResourceDef(code = "GROUP_CATEGORY", name = "Nhóm danh mục")
@Entity
@Table(schema = "system", name = "sys_group_category")
class GroupCategory(
    var parentId: UUID? = null,
) : ACategory(), ICategoryCanDelete