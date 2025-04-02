package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_category")
class EmployeePartnerOrg(
    var groupId: Long? = null,
    var groupCode: String? = null,
    var isDefault: Boolean = false,
    var parentId: Long? = null,
) : ACategory(), ICategory {
}