package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_group_category")
class GroupCategory(
    var parentId: UUID? = null,
) : ACategory(), ICategoryCanDelete