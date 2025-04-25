package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.entity.ProtocolConfig
import java.io.Serializable
import java.time.LocalDateTime

class ProtocolConfigDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdateAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val isDeleted: Boolean = false,
    val orderNum: Int? = 0,
    var type: Int? = null,
    var protocolId: Long? = null,
    var groupInfo: Long? = null,
    var parentId: Long? = null,
    var required: Boolean? = null,

    var protocolName: String? = null,
    var groupInfoName: String? = null,
    var parentName: String? = null,
) : Serializable {
    constructor(
        protocolConfig: ProtocolConfig,
        protocol: Protocol?,
        groupInfo: Category?,
        parentProtocolConfig: ProtocolConfig?
    ) : this(
        createdAt = protocolConfig.createdAt,
        createdBy = protocolConfig.createdBy,
        lastUpdateAt = protocolConfig.lastUpdateAt,
        lastUpdateBy = protocolConfig.lastUpdateBy,
        id = protocolConfig.id,
        code = protocolConfig.code,
        name = protocolConfig.name,
        description = protocolConfig.description,
        isActive = protocolConfig.isActive,
        isDeleted = protocolConfig.isDeleted,
        orderNum = protocolConfig.orderNum,
        type = protocolConfig.type,
        protocolId = protocolConfig.protocolId,
        groupInfo = protocolConfig.groupInfo,
        parentId = protocolConfig.parentId,
        required = protocolConfig.required,
        protocolName = protocol?.name,
        groupInfoName = groupInfo?.name,
        parentName = parentProtocolConfig?.name,
    )
}