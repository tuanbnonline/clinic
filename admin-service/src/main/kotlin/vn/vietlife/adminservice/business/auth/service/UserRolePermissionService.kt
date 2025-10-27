package vn.vietlife.adminservice.business.auth.service

//import org.springframework.stereotype.Service
//import vn.vietlife.adminservice.business.auth.entity.id.UserMenuPermissionId
//import vn.vietlife.adminservice.business.auth.repository.UserRolePermissionRepository
//import vn.vietlife.utils.RequestUtils
//import java.util.*

//@Service
//class UserRolePermissionService(
//    private val requestUtils: RequestUtils,
//    private val userRolePermissionRepository: UserRolePermissionRepository
//) {
//    fun getByUser(userId: UUID?): List<UserMenuPermissionId> {
//        val siteId = requestUtils.getSiteId()
//        var currentUserId = requestUtils.getUserId()
//
//        if (userId == null) {
//            currentUserId = requestUtils.getUserId()
//        }
//
//        if (siteId != null && currentUserId != null) {
//            return userRolePermissionRepository.findById_SiteIdAndId_UserId(siteId, currentUserId).map { it.id }
//        }
//        return listOf()
//    }
//}
