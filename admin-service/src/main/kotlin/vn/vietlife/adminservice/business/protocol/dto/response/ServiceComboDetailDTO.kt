package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import java.io.Serializable
import java.time.LocalDateTime

class ServiceComboDetailDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdateAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val description: String? = null,
    val orderNum: Int? = 0,
    var comboId: Long? = null,
    var serviceId: Long? = null,
    var priceTypeId: Long? = null,
    var priceBasic: Double? = null,
    var priceCombo: Double? = null,
    var quantity: Int? = null,
    var discountRate: Double? = null,
    var discountValue: Double? = null,

    var serviceName: String? = null,
    var serviceCode: String? = null,
    var serviceGroupId: Long? = null,
) : Serializable {
    constructor(serviceComboDetail: ServiceComboDetail, service: Service) : this(
        createdAt = serviceComboDetail.createdAt,
        createdBy = serviceComboDetail.createdBy,
        lastUpdateAt = serviceComboDetail.lastUpdateAt,
        lastUpdateBy = serviceComboDetail.lastUpdateBy,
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

        serviceName = service.name,
        serviceCode = service.code,
        serviceGroupId = service.serviceGroupId
    )
}