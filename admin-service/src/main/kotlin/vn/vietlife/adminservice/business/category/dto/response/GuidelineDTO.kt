package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Guideline
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import java.io.Serializable
import java.util.*

class GuidelineDTO(
    val id: UUID? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val orderNum: Int? = 0,
    val protocolId: UUID? = null,
    val protocolName: String? = null,
) : Serializable {
    constructor(guideline: Guideline, protocol: Protocol?) : this(
        id = guideline.id,
        name = guideline.name,
        description = guideline.description,
        isActive = guideline.isActive,
        orderNum = guideline.orderNum,
        protocolId = guideline.protocolId,
        protocolName = protocol?.name
    )
}