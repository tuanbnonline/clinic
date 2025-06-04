package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import java.io.Serializable
import java.math.BigDecimal

data class ServiceTemplateDetailDTO(
    val id: Long? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val orderNum: Int? = 0,

    var serviceTemplateId: Long? = null,
    var serviceId: Long? = null,
    var quantity: Int? = null,
    var unitId: Long? = null,
    var unitName: String? = null,

    var serviceTemplateName: String? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupId: Long? = null,

    var price: BigDecimal? = null,
) : Serializable {
    constructor(
        serviceTemplateDetail: ServiceTemplateDetail,
        serviceTemplate: ServiceTemplate?,
        service: Service?,
        unit: Category?,
        servicePrice: ServicePriceDetail?
    ) : this(
        id = serviceTemplateDetail.id,
        description = serviceTemplateDetail.description,
        isActive = serviceTemplateDetail.isActive,
        orderNum = serviceTemplateDetail.orderNum,
        serviceTemplateId = serviceTemplateDetail.serviceTemplateId,
        serviceId = serviceTemplateDetail.serviceId,
        quantity = serviceTemplateDetail.quantity,

        unitId = unit?.id,
        unitName = unit?.name,

        serviceTemplateName = serviceTemplate?.name,
        serviceCode = service?.code,
        serviceName = service?.name,
        serviceGroupId = service?.serviceGroupId,

        price = servicePrice?.price
    )
}