package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserSite}
 */
data class UserSiteDTO(
    var userId: Long? = null,
    var userName: String? = null,
    var siteId: Long? = null,
    var siteName: String? = null,
    var id: Long? = null
) : Serializable