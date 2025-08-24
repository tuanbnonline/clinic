package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg}
 */
data class EmployeePartnerOrgDTO(
    var id: UUID? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var orderNum: Int? = 0,
    var partnerId: UUID? = null,
    var partnerName: String? = null,
    var orgId: UUID? = null,
    var orgName: String? = null,
    var specId: UUID? = null,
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