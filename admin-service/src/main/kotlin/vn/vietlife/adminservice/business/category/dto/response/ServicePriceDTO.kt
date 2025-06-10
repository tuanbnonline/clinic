package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServicePrice
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePrice}
 */
data class ServicePriceDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var siteId: Long? = null,
    var siteName: String? = null,
    var date: LocalDate? = null,
    var docNum: String? = null,
    var priceType: Long? = null,
    var priceTypeName: String? = null,
    var state: Long? = null,
    var stateName: String? = null,
    var attachmentId: Long? = null,
    var attachmentPath: String? = null,
    var version: Long? = null,
) : Serializable {
    constructor(sp: ServicePrice, siteName: String?, stateName: String?, priceTypeName: String?) : this(
        createdAt = sp.createdAt,
        createdBy = sp.createdBy,
        lastUpdatedAt = sp.lastUpdatedAt,
        lastUpdateBy = sp.lastUpdatedBy,
        id = sp.id,
        code = sp.code,
        name = sp.name,
        description = sp.description,
        isActive = sp.isActive,
        isDeleted = sp.isDeleted,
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
    ) {
    }
}