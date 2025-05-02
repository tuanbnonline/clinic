package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import java.io.Serializable

data class ServiceTemplateDTO(
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val orderNum: Int? = 0,

    var specialityId: Long? = null,
    var protocolId: Long? = null,
    var private: Boolean? = null,
    var owner: Long? = null,

    var specialityName: String? = null,
    var protocolName: String? = null,
    var ownerName: String? = null,
) : Serializable {
    constructor(
        serviceTemplate: ServiceTemplate,
        employee: Employee?,
        speciality: Category?,
        protocol: Protocol?
    ) : this(
        id = serviceTemplate.id,
        code = serviceTemplate.code,
        name = serviceTemplate.name,
        description = serviceTemplate.description,
        isActive = serviceTemplate.isActive,
        orderNum = serviceTemplate.orderNum,
        specialityId = serviceTemplate.specialityId,
        protocolId = serviceTemplate.protocolId,
        private = serviceTemplate.private,
        owner = employee?.id,

        specialityName = speciality?.name,
        protocolName = protocol?.name,
        ownerName = employee?.fullName
    )
}