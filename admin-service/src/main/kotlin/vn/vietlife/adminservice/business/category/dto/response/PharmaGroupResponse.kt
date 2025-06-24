package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaGroup
import vn.vietlife.adminservice.business.category.entity.PharmaType
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaGroup}
 */
data class PharmaGroupResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var pharmaTypeId: Long? = null,
    var pharmaTypeName: String? = null,
) : Serializable {
    constructor(pg: PharmaGroup, pharmaType: PharmaType) : this(
        createdAt = pg.createdAt,
        createdBy = pg.createdBy,
        lastUpdatedAt = pg.lastUpdatedAt,
        lastUpdatedBy = pg.lastUpdatedBy,
        id = pg.id,
        code = pg.code,
        name = pg.name,
        description = pg.description,
        isActive = pg.isActive,
        isDeleted = pg.isDeleted,
        orderNum = pg.orderNum,
        pharmaTypeId = pg.pharmaTypeId,
        pharmaTypeName = pharmaType.name,
    )
}