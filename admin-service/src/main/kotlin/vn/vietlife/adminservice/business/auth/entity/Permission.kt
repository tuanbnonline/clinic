package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "PERMISSION", name = "Quyền")
@Entity
@Table(schema = "system", name = "sys_permission")
data class Permission(
    var actionId: UUID? = null,
    var resourceId: UUID? = null,
) : ACategory()