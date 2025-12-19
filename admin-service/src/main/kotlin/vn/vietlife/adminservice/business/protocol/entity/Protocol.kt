package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import vn.vietlife.core.constant.Scope
import vn.vietlife.sercurity.resource.ResourceDef
import java.util.*

@ResourceDef(code = "PROTOCOL", name = "Protocol")
@Entity
@Table(schema = "system", name = "sys_protocol")
data class Protocol(
    var typeId: UUID? = null,
    var shortName: String? = null,
    var specialtyId: UUID? = null,
    var scope: Scope? = null,
) : ACategory(), ICategoryCanDelete