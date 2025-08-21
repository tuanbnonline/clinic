package vn.vietlife.adminservice.business.protocol.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Site
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import java.io.Serializable
import java.time.LocalDate
import java.util.*

class ServiceComboDTO(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean = true,
    val orderNum: Int? = 0,
    var comboTypeId: UUID? = null,
    var comboTypeName: String? = null,
    var protocolId: UUID? = null,
    var protocolName: String? = null,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var activeDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var discountRate: Float? = null,
    var price: Double? = null,
    var priceSell: Double? = null,
    var servicePriceType: UUID? = null,
    var servicePriceTypeName: String? = null,
) : Serializable {
    constructor(
        serviceCombo: ServiceCombo,
        site: Site?,
        comboType: Category?,
        priceType: Category?,
        protocol: Protocol?
    ) : this(
        id = serviceCombo.id,
        code = serviceCombo.code,
        name = serviceCombo.name,
        description = serviceCombo.description,
        isActive = serviceCombo.isActive,
        orderNum = serviceCombo.orderNum,
        comboTypeId = serviceCombo.comboTypeId,
        comboTypeName = comboType?.name,
        protocolId = serviceCombo.protocolId,
        protocolName = protocol?.name,
        siteId = site?.id,
        siteName = site?.name,

        activeDate = serviceCombo.activeDate,
        expireDate = serviceCombo.expireDate,
        discountRate = serviceCombo.discountRate,
        price = serviceCombo.price,
        priceSell = serviceCombo.priceSell,

        servicePriceType = serviceCombo.servicePriceType,
        servicePriceTypeName = priceType?.name
    )
}