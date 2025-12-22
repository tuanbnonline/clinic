package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategoryWithoutCodeName
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.util.*

@Entity
@Table(schema = "system", name = "sys_protocol_services")
data class ProtocolServices(
    var protocolId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
) : ACategoryWithoutCodeName(), ICategoryCanDelete