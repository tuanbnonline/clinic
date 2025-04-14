package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.UserSite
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
) : Serializable {
    constructor(c: UserSite, userName: String?, siteName: String?) : this(
        userId = c.userId,
        userName = userName,
        siteId = c.siteId,
        siteName = siteName,
        id = c.id,
    )
}