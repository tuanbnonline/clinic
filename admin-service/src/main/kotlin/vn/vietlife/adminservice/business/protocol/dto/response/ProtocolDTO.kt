package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Scope
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import java.io.Serializable
import java.time.LocalDateTime

class ProtocolDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdatedAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val isDeleted: Boolean? = false,
    val orderNum: Int? = 0,
    var typeId: Long? = null,
    var typeName: String? = null,
    var shortName: String? = null,
    var specialtyId: Long? = null,
    var specialtyName: String? = null,
    var scope: Scope? = null,
) : Serializable {
    constructor(protocol: Protocol, type: Category?, specialty: Category?) : this(
        createdAt = protocol.createdAt,
        createdBy = protocol.createdBy,
        lastUpdatedAt = protocol.lastUpdatedAt,
        lastUpdateBy = protocol.lastUpdatedBy,
        id = protocol.id,
        code = protocol.code,
        name = protocol.name,
        description = protocol.description,
        isActive = protocol.isActive,
        isDeleted = protocol.isDeleted,
        orderNum = protocol.orderNum,
        typeId = protocol.typeId,
        typeName = type?.name,
        shortName = protocol.shortName,
        specialtyId = protocol.specialtyId,
        specialtyName = specialty?.name,
        scope = protocol.scope
    )
}