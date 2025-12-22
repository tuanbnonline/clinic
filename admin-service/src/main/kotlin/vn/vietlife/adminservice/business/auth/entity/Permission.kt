package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import java.util.*

@Entity
@Table(schema = "system", name = "sys_permission")
data class Permission(
    var actionId: UUID? = null,
    var resourceId: UUID? = null,
) : ACategory()