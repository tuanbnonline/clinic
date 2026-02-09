package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.entity.PharmaClass
import vn.vietlife.adminservice.business.category.entity.PharmaType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaClass}
 */
data class PharmaClassDTO(
    var index: Int? = 0,
    override var id: UUID? = null,
    override var code: String? = null,
    override var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    override var orderNum: Int? = 0,
    var pharmaTypeName: String? = null,
    var pharmaTypeId: UUID? = null,
) : BaseCategory(), Serializable {
    constructor(pharmaClass: PharmaClass, pharmaType: PharmaType?) : this(
        id = pharmaClass.id,
        code = pharmaClass.code,
        name = pharmaClass.name,
        description = pharmaClass.description,
        isActive = pharmaClass.isActive,
        isDeleted = pharmaClass.isDeleted,
        orderNum = pharmaClass.orderNum,
        pharmaTypeName = pharmaType?.name,
        pharmaTypeId = pharmaType?.id
    )
}