package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.util.*

data class ServicePriceCurrentServiceTypeServiceGroupResponse(
    val serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeName: String? = null,
) {
    constructor(serviceGroup: ServiceGroup, serviceType: Category?) : this(
        serviceGroupId = serviceGroup.id,
        serviceGroupName = serviceGroup.name,
        serviceTypeId = serviceType?.id,
        serviceTypeName = serviceType?.name
    )
}

data class ServicePriceCurrentServiceResponse(
    val serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeName: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
) {
    constructor(service: Service, serviceGroup: ServiceGroup?, serviceType: Category?) : this(
        serviceId = service.id,
        serviceCode = service.code,
        serviceName = service.name,

        serviceGroupId = serviceGroup?.id,
        serviceGroupName = serviceGroup?.name,
        serviceTypeId = serviceType?.id,
        serviceTypeName = serviceType?.name
    )
}
