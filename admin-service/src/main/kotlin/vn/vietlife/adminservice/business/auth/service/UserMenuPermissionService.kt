package vn.vietlife.adminservice.business.auth.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.repository.UserMenuPermissionRepository
import vn.vietlife.utils.RequestUtils

@Service
class UserMenuPermissionService(
    private val requestUtils: RequestUtils,
    private val userMenuPermissionRepository: UserMenuPermissionRepository,
) {
    fun getByUserSite(siteId: Long, userId: Long) = userMenuPermissionRepository.findBySiteIdAndUserId(siteId, userId)
}
