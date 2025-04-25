package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_service_combo")
data class ServiceCombo(
    var comboTypeId: Long? = null,
    var protocolId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}