package vn.vietlife.adminservice.business.auth.dto.request

import java.util.UUID

data class CopyUserPermissionRequest(
    val copyToUserId: UUID?,
    val copyFromUserId: UUID?
)