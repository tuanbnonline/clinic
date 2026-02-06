package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Site
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Site}
 */
data class SiteDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var siteTypeId: UUID? = null,
    var siteTypeName: String? = null,
    var areaId: UUID? = null,
    var areaName: String? = null,
    var fullName: String? = null,
    var documentName: String? = null,
    var fullAdd: String? = null,
    var email: String? = null,
    var faxNumber: String? = null,
    var phoneNumber: String? = null,
    var provinceName: String? = null,
) : Serializable {
    constructor(c: Site, siteTypeName: String?, areaName: String?, provinceName: String?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        siteTypeId = c.siteTypeId,
        siteTypeName = siteTypeName,
        areaId = c.areaId,
        areaName = areaName,
        fullName = c.fullName,
        documentName = c.documentName,
        fullAdd = c.fullAdd,
        email = c.email,
        faxNumber = c.faxNumber,
        phoneNumber = c.phoneNumber,
        provinceName = provinceName
    )
}