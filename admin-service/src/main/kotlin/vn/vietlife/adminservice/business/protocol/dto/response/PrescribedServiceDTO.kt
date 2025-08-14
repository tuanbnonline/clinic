package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import java.math.BigDecimal
import java.util.*

data class PrescribedServiceDTO(
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupId: UUID? = null,
    var priceTypeId: UUID? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    var departmentIds: List<UUID?> = ArrayList(),
) {
    constructor(
        service: Service?,
        serviceComboDetail: ServiceComboDetail?,
        serviceDept: ServiceDept?,
    ) : this(
        serviceId = service?.id,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,
        price = serviceComboDetail?.priceBasic?.toBigDecimal(),
        quantity = serviceComboDetail?.quantity,
        departmentIds = listOf(serviceDept?.deptId)
    )

    constructor(
        service: Service?,
        servicePriceDetail: ServicePriceDetail?,
        serviceTemplateDetail: ServiceTemplateDetail?,
        serviceDept: ServiceDept?,
    ) : this(
        serviceId = service?.id,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,
        price = servicePriceDetail?.price,
        quantity = serviceTemplateDetail?.quantity,
        departmentIds = listOf(serviceDept?.deptId)
    )
}