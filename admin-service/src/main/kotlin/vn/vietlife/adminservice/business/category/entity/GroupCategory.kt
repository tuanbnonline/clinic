package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(
    name = "sys_group_category",
    uniqueConstraints = [UniqueConstraint(columnNames = ["code", "isDeleted"])]
)
class GroupCategory(
    var parentId: Long? = null,
) : ACategory(), ICategory {
}