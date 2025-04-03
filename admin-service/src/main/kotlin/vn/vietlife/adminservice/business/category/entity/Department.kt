package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_department")
class Department(
    var siteId: Long? = null,
    var blockId: Long? = null,
    var typeId: Long? = null,
    var nameEn: String? = null,
    var nameShort: String? = null,
    var parentId: Long? = null,
    var path: String? = null,
    var managerId: Long? = null,
    var status: Status? = null,
) : ACategory(), ICategoryCanDelete {
    enum class Status {
        STATUS1
    }
}