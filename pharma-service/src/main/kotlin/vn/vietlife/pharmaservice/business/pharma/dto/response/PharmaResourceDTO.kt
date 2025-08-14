package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.entity.PharmaResource
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.pharmaservice.business.pharma.entity.PharmaResource}
 */
data class PharmaResourceDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var orderNum: Int? = null,
    var isDefault: Boolean? = null
) : Serializable {
    constructor(
        c: PharmaResource,
    ) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        orderNum = c.orderNum,
        isDefault = c.isDefault,
    )
}