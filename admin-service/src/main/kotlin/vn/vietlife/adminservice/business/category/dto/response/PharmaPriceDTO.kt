package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaPrice
import java.io.Serializable
import java.time.LocalDate
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaPrice}
 */
data class PharmaPriceDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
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
    var version: Long? = null,
    var index: Int? = 0,
    var activeStatus: String? = null,
    var effectiveDateString: String? = null,
) : Serializable {
    constructor(sp: PharmaPrice, siteName: String?, stateName: String?, priceTypeName: String?) : this(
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
    )
}