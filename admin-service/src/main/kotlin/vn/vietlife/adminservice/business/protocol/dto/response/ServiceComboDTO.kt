package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

class ServiceComboDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: String? = null,
    val lastUpdateAt: LocalDateTime? = null,
    val lastUpdateBy: String? = null,
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val isDeleted: Boolean = false,
    val orderNum: Int? = 0,
    var comboTypeId: Long? = null,
    var comboTypeName: String? = null,
    var protocolId: Long? = null,
    var protocolName: String? = null,
    var activeDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var discountRate: Float? = null,
    var price: Double? = null,
    var priceSell: Double? = null,
    var servicePriceType: Long? = null,
    var servicePriceTypeName: String? = null,
) : Serializable {
    constructor(serviceCombo: ServiceCombo, comboType: Category?, priceType: Category?, protocol: Protocol?) : this(
        createdAt = serviceCombo.createdAt,
        createdBy = serviceCombo.createdBy,
        lastUpdateAt = serviceCombo.lastUpdateAt,
        lastUpdateBy = serviceCombo.lastUpdateBy,
        id = serviceCombo.id,
        code = serviceCombo.code,
        name = serviceCombo.name,
        description = serviceCombo.description,
        isActive = serviceCombo.isActive,
        isDeleted = serviceCombo.isDeleted,
        orderNum = serviceCombo.orderNum,
        comboTypeId = serviceCombo.comboTypeId,
        comboTypeName = comboType?.name,
        protocolId = serviceCombo.protocolId,
        protocolName = protocol?.name,

        activeDate = serviceCombo.activeDate,
        expireDate = serviceCombo.expireDate,
        discountRate = serviceCombo.discountRate,
        price = serviceCombo.price,
        priceSell = serviceCombo.priceSell,

        servicePriceType = serviceCombo.servicePriceType,
        servicePriceTypeName = priceType?.name
    )
}