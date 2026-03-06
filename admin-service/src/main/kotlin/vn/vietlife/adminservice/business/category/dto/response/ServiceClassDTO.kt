package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.ServiceClass
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceGroup}
 */
data class ServiceClassDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,

    val speciality: UUID? = null,
    val specialityName: String? = null,
    val serviceGroup: UUID? = null,
    val serviceGroupName: String? = null,
) : Serializable {
    constructor(
        sg: ServiceClass,
        speciality: Category? = null,
        serviceGroup: ServiceGroup? = null,
    ) : this(
        id = sg.id,
        code = sg.code,
        name = sg.name,
        description = sg.description,
        isActive = sg.isActive,
        orderNum = sg.orderNum,
        speciality = speciality?.id,
        specialityName = speciality?.name,
        serviceGroup = serviceGroup?.id,
        serviceGroupName = serviceGroup?.name,
    )
}