package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_department")
class Department(
    var siteId: UUID? = null,
    var blockId: UUID? = null,
    var typeId: UUID? = null,
    var nameEn: String? = null,
    var nameShort: String? = null,
    var parentId: UUID? = null,
    var path: String? = null,
    var managerId: UUID? = null,
    var status: Status? = null,
) : ACategory(), ICategoryCanDelete {
    enum class Status {
        STATUS1
    }
}