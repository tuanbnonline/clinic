package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.entity.PharmaCategory
import vn.vietlife.adminservice.business.category.entity.PharmaType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaCategory}
 */
data class PharmaCategoryDTO(
    var index: Int? = 0,
    override var id: UUID? = null,
    override var code: String? = null,
    override var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    override var orderNum: Int? = 0,
    var pharmaTypeName: String? = null,
    var pharmaTypeId: UUID? = null,
) : BaseCategory(), Serializable {
    constructor(c: PharmaCategory, pharmaType: PharmaType?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        pharmaTypeName = pharmaType?.name,
        pharmaTypeId = pharmaType?.id
    )
}