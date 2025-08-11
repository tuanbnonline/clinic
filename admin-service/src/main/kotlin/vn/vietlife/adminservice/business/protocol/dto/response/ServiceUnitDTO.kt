package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Service}
 */
data class ServiceUnitDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var orderNum: Int? = 0,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceGroupCode: String? = null,
    var unit: UUID? = null,
    var unitName: String? = null,
) : Serializable {
    constructor(s: Service, group: ServiceGroup?, unit: Category?) : this(
        id = s.id,
        code = s.code,
        name = s.name,
        description = s.description,
        orderNum = s.orderNum,
        serviceGroupId = s.serviceGroupId,
        serviceGroupName = group?.name,
        serviceGroupCode = s.serviceGroupCode,
        unit = s.unit,
        unitName = unit?.name,
    ) {

    }
}