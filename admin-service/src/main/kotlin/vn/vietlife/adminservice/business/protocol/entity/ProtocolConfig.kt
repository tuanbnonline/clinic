package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_protocol_config")
data class ProtocolConfig(
    var protocolId: Long? = null,
    var groupInfo: Long? = null,
    var parentId: Long? = null,
    var type: Int? = null,
    var required: Boolean? = null
) : ACategory(), ICategoryCanDelete {
}