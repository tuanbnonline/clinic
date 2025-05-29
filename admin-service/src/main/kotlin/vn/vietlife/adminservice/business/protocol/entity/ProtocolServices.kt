package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategoryWithoutCodeName
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_protocol_services")
data class ProtocolServices(
    var protocolId: Long? = null,
    var speciality: Long? = null,
    var serviceId: Long? = null
) : ACategoryWithoutCodeName(), ICategoryCanDelete {
}