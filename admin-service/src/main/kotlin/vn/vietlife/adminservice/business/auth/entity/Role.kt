package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "ROLE", name = "Vai trò")
@Entity
@Table(schema = "system", name = "sys_role")
class Role(
    var siteId: UUID? = null,
) : ACategory(), ICategoryCanDelete