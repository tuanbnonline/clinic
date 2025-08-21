package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaGroup
import vn.vietlife.adminservice.business.category.entity.PharmaType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaGroup}
 */
data class PharmaGroupResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var orderNum: Int? = 0,
    var pharmaTypeId: UUID? = null,
    var pharmaTypeName: String? = null,
) : Serializable {
    constructor(pg: PharmaGroup, pharmaType: PharmaType?) : this(
        id = pg.id,
        code = pg.code,
        name = pg.name,
        description = pg.description,
        isActive = pg.isActive,
        orderNum = pg.orderNum,
        pharmaTypeId = pg.pharmaTypeId,
        pharmaTypeName = pharmaType?.name,
    )
}