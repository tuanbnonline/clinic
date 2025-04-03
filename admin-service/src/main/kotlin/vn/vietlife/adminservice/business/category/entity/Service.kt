package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_service")
class Service(
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupCode: String? = null,
    var orderNum: Long? = null,
) : ACategory(), ICategoryCanDelete {
}