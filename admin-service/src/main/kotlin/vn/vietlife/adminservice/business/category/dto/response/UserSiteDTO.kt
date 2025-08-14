package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.UserSite
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.UserSite}
 */
data class UserSiteDTO(
    var userId: UUID? = null,
    var userName: String? = null,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var id: UUID? = null
) : Serializable {
    constructor(c: UserSite, userName: String?, siteName: String?) : this(
        userId = c.userId,
        userName = userName,
        siteId = c.siteId,
        siteName = siteName,
        id = c.id,
    )
}