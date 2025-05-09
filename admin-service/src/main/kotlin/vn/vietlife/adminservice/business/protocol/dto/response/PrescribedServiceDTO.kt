package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail

class PrescribedServiceDTO(
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupId: Long? = null,
    var priceTypeId: Long? = null,
    var price: Double? = null,
    var quantity: Int? = null,
) {
    constructor(
        service: Service?,
        serviceComboDetail: ServiceComboDetail?
    ) : this(
        serviceId = service?.id,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,
        price = serviceComboDetail?.priceBasic,
        quantity = serviceComboDetail?.quantity,
    )

    constructor(
        service: Service?,
        servicePriceDetail: ServicePriceDetail?,
        serviceTemplateDetail: ServiceTemplateDetail?,
    ) : this(
        serviceId = service?.id,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,
        price = servicePriceDetail?.price,
        quantity = serviceTemplateDetail?.quantity,
    )
}