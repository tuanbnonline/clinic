package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg}
 */
data class EmployeePartnerOrgDTO(
    var id: Long? = null,
    var description: String? = null,
    var isActive: Boolean = true,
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
        id = c.id,
        partnerId = c.partnerId,
        partnerName = partnerName,
        orgId = c.orgId,
        orgName = orgName,
        specId = c.specId,
        specName = specName,
    )
}