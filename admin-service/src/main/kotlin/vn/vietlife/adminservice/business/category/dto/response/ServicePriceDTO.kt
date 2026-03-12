package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.core.constant.admin.ServicePriceDetailModifiedStatus
import java.io.Serializable
import java.time.LocalDate
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePrice}
 */
data class ServicePriceDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var date: LocalDate? = null,
    var docNum: String? = null,
    var priceType: UUID? = null,
    var priceTypeName: String? = null,
    var state: UUID? = null,
    var stateName: String? = null,
    var attachmentId: UUID? = null,
    var attachmentPath: String? = null,
    var version: Long? = null,
    var servicePriceDetailModifiedStatus: ServicePriceDetailModifiedStatus? = null,

    ) : Serializable {
    constructor(sp: ServicePrice, siteName: String?, stateName: String?, priceTypeName: String?) : this(
        id = sp.id,
        code = sp.code,
        name = sp.name,
        description = sp.description,
        isActive = sp.isActive,
        orderNum = sp.orderNum,
        siteId = sp.siteId,
        siteName = siteName,
        date = sp.date,
        docNum = sp.docNum,
        priceType = sp.priceType,
        priceTypeName = priceTypeName,
        state = sp.state,
        stateName = stateName,
        version = sp.version,
        servicePriceDetailModifiedStatus = sp.servicePriceDetailModifiedStatus
    )
}