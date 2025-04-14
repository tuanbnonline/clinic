package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg}
 */
data class EmployeePartnerOrgDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var createdByName: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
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
) : Serializable