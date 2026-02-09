package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaGroup
import vn.vietlife.adminservice.business.category.entity.PharmaType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaGroup}
 */
data class PharmaGroupDTO(
    var index: Int? = 0,
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var pharmaTypeId: UUID? = null,
    var pharmaTypeName: String? = null,
    var activeStatus: String? = null,
) : Serializable {
    constructor(c: PharmaGroup, p: PharmaType?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        pharmaTypeId = c.pharmaTypeId,
        pharmaTypeName = p?.name
    )
}