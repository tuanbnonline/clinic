package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.util.*

@Entity
@Table(schema = "system", name = "sys_protocol_config")
data class ProtocolConfig(
    var protocolId: UUID? = null,
    var groupInfo: UUID? = null,
    var parentId: UUID? = null,
    var type: Int? = null,
    var required: Boolean? = null,
) : ACategory(), ICategoryCanDelete