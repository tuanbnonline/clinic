package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "DEPARTMENT", name = "Đơn vị phòng ban")
@Entity
@Table(schema = "system", name = "sys_department")
class Department(
    var siteId: UUID? = null,
    var blockId: UUID? = null,
    var typeId: UUID? = null,
    var nameEn: String? = null,
    var areaId: UUID? = null,
    var nameShort: String? = null,
    var parentId: UUID? = null,
    var path: String? = null,
    var managerId: UUID? = null,
) : ACategory(), ICategoryCanDelete