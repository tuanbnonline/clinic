package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Scope
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import java.io.Serializable
import java.util.*

class ProtocolDTO(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val orderNum: Int? = 0,
    var typeId: UUID? = null,
    var typeName: String? = null,
    var shortName: String? = null,
    var specialtyId: UUID? = null,
    var specialtyName: String? = null,
    var scope: Scope? = null,
) : Serializable {
    constructor(protocol: Protocol, type: Category?, specialty: Category?) : this(
        id = protocol.id,
        code = protocol.code,
        name = protocol.name,
        description = protocol.description,
        isActive = protocol.isActive,
        orderNum = protocol.orderNum,
        typeId = protocol.typeId,
        typeName = type?.name,
        shortName = protocol.shortName,
        specialtyId = protocol.specialtyId,
        specialtyName = specialty?.name,
        scope = protocol.scope
    )
}