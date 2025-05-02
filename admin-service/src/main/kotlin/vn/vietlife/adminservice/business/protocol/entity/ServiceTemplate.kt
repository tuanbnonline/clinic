package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_service_template")
data class ServiceTemplate(
    var specialityId: Long? = null,
    var protocolId: Long? = null,
    var private: Boolean? = null,
    var owner: Long? = null,
) : ACategory(), ICategoryCanDelete {
}