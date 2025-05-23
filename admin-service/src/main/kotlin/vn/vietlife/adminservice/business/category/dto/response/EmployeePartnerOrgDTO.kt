package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg}
 */
data class EmployeePartnerOrgDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var createdByName: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var partnerId: Long? = null,
    var partnerName: String? = null,
    var orgId: Long? = null,
    var orgName: String? = null,
    var specId: Long? = null,
    var specName: String? = null
) : Serializable {
    constructor(
        c: EmployeePartnerOrg,
        partnerName: String?,
        orgName: String?,
        specName: String?,
    ) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        partnerId = c.partnerId,
        partnerName = partnerName,
        orgId = c.orgId,
        orgName = orgName,
        specId = c.specId,
        specName = specName,
    )
}