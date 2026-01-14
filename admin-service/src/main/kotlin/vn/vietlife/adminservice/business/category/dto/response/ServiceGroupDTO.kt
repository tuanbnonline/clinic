package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceGroup}
 */
data class ServiceGroupDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var typeId: UUID? = null,
    var typeName: String? = null,
    var typeCode: String? = null,
    var sampleTypeId: UUID? = null,
    var sampleTypeName: String? = null,
    var sampleTypeCode: String? = null
) : Serializable {
    constructor(sg: ServiceGroup, c: Category?, st: Category?) : this(
        id = sg.id,
        code = sg.code,
        name = sg.name,
        description = sg.description,
        isActive = sg.isActive,
        orderNum = sg.orderNum,
        typeId = sg.typeId,
        typeCode = c?.code,
        typeName = c?.name,
        sampleTypeId = sg.sampleTypeId,
        sampleTypeName = st?.name,
        sampleTypeCode = st?.code,
    )
}