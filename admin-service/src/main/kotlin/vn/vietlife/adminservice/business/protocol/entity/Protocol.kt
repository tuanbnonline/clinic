package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import vn.vietlife.adminservice.business.category.entity.Scope
import java.util.*

@Entity
@Table(name = "sys_protocol")
data class Protocol(
    var typeId: UUID? = null,
    var shortName: String? = null,
    var specialtyId: UUID? = null,
    var scope: Scope? = null,
) : ACategory(), ICategoryCanDelete {
}