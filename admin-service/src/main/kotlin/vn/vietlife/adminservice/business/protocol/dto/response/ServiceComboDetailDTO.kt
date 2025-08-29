package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import java.io.Serializable
import java.util.*

class ServiceComboDetailDTO(
    val id: UUID? = null,
    val description: String? = null,
    val orderNum: Int? = 0,
    var comboId: UUID? = null,
    var serviceId: UUID? = null,
    var priceTypeId: UUID? = null,
    var priceBasic: Double? = null,
    var priceCombo: Double? = null,
    var quantity: Int? = null,
    var discountRate: Double? = null,
    var discountValue: Double? = null,

    var serviceName: String? = null,
    var serviceCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
) : Serializable {
    constructor(serviceComboDetail: ServiceComboDetail, service: Service?, serviceGroup: ServiceGroup?) : this(
        id = serviceComboDetail.id,
        description = serviceComboDetail.description,
        orderNum = serviceComboDetail.orderNum,
        comboId = serviceComboDetail.comboId,
        serviceId = serviceComboDetail.serviceId,
        priceTypeId = serviceComboDetail.priceTypeId,
        priceBasic = serviceComboDetail.priceBasic,
        priceCombo = serviceComboDetail.priceCombo,
        quantity = serviceComboDetail.quantity,
        discountRate = serviceComboDetail.discountRate,
        discountValue = serviceComboDetail.discountValue,

        serviceName = service?.name,
        serviceCode = service?.code,
        serviceGroupId = service?.serviceGroupId,
        serviceGroupName = serviceGroup?.name,
    )
}