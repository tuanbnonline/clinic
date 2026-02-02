package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.service.UserRoleMenuActionService
import vn.vietlife.adminservice.business.category.dto.SiteDepartmentsRoles
import vn.vietlife.adminservice.business.category.dto.request.UserAccountRequest
import vn.vietlife.adminservice.business.category.dto.response.UserProjection
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.adminservice.business.category.entity.UserDept
import vn.vietlife.adminservice.business.category.entity.UserRole
import vn.vietlife.adminservice.business.category.exception.UserNotFoundException
import vn.vietlife.adminservice.business.category.exception.UserValidateException
import vn.vietlife.adminservice.business.category.repository.UserDeptRepository
import vn.vietlife.adminservice.business.category.repository.UserRepository
import vn.vietlife.adminservice.business.category.repository.UserRoleRepository
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AuthClient
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userDeptRepository: UserDeptRepository,
    private val userRoleRepository: UserRoleRepository,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val authClient: AuthClient,
    private val requestUtils: RequestUtils,
) {
    fun search(userTitle: String?, username: String?, employeeName: String?, status: UserStatus?, pageable: Pageable): Page<UserProjection> {
        val userTitleQuery = StringFormat.addWildcards(userTitle)
        val usernameQuery = StringFormat.addWildcards(username)
        val employeeNameQuery = StringFormat.addWildcards(employeeName)

        return userRepository.search(userTitleQuery, usernameQuery, employeeNameQuery, status?.name, UserStatus.DELETED.name, pageable)
    }

    @Transactional
    fun create(userAccountRequest: UserAccountRequest): User {
        var user = userAccountRequest.toUser()
        if (user.employeeId != null && userRepository.existsByEmployeeIdAndStatusNot(user.employeeId!!)) {
            throw UserValidateException("employeeAssigned", "Nhân viên đã được gán")
        }
        user = userRepository.save(user)

        saveUserCredential(user.id!!, userAccountRequest)

        return user
    }

    fun update(userId: UUID, userAccountRequest: UserAccountRequest): User {
        var user = userAccountRequest.toUser()
        val savedUser = getById(userId)

        if (savedUser.employeeId != user.employeeId && user.employeeId != null && userRepository.existsByEmployeeIdAndStatusNot(
                user.employeeId!!
            )
        ) {
            throw UserValidateException("employeeAssigned", "Nhân viên đã được gán")
        }
        user.id = userId
        user = userRepository.save(user)

        saveUserCredential(user.id!!, userAccountRequest)

        return user
    }

    private fun saveUserCredential(userId: UUID, userAccountRequest: UserAccountRequest) {
        if (userAccountRequest.username != null) {
            if (userAccountRequest.password == null) {
                throw UserValidateException("passwordEmpty", "Yêu cầu nhập mật khẩu")
            } else {
                authClient.saveUserCredentials(userId, userAccountRequest.toUserCredential(userId))
            }
        }
    }

    fun getActive(status: UserStatus?) =
        if (status == null) userRepository.findByStatus() else userRepository.findByStatus(status)

    fun getById(userId: UUID): User {
        return userRepository.findById(userId).orElseThrow {
            UserNotFoundException("userNotFound", "Không tìm thấy người dùng")
        }
    }

    fun delete(userId: UUID): User {
        val user = getById(userId)
        user.status = UserStatus.DELETED

        return userRepository.save(user)
    }

    fun getUserSiteDepartmentsRoles(userId: UUID): List<SiteDepartmentsRoles> {
        val userDepartments = userDeptRepository.findByUserId(userId)
        val userRoles = userRoleRepository.findByUserId(userId)

        val siteDepartments = userDepartments
            .filter { it.siteId != null && it.deptId != null }
            .groupBy { it.siteId!! }
            .mapValues { entry -> entry.value.mapNotNull { it.deptId } }

        val siteRoles = userRoles
            .filter { it.siteId != null && it.roleId != null }
            .groupBy { it.siteId!! }
            .mapValues { entry -> entry.value.mapNotNull { it.roleId } }

        val siteIds = (siteDepartments.keys + siteRoles.keys).toSet()

        return siteIds.map { siteId ->
            val deptIds = siteDepartments[siteId] ?: emptyList()
            val roleIds = siteRoles[siteId] ?: emptyList()
            SiteDepartmentsRoles(siteId, deptIds, roleIds)
        }
    }

    @Transactional
    fun saveUserSiteDepartmentsRoles(userId: UUID, siteDepartmentsRoles: SiteDepartmentsRoles): SiteDepartmentsRoles {
        val siteId = siteDepartmentsRoles.siteId

        val userDepartments = siteDepartmentsRoles.departmentIds.map { departmentId ->
            UserDept(null, userId, siteId, departmentId)
        }
        val userRoles = siteDepartmentsRoles.roleIds.map { roleId ->
            UserRole(null, userId, siteId, roleId)
        }

        userDeptRepository.deleteByUserIdAndSiteId(userId, siteId)
        userRoleRepository.deleteByUserIdAndSiteId(userId, siteId)

        userDeptRepository.saveAll(userDepartments)
        userRoleRepository.saveAll(userRoles)

        userRoleMenuActionService.syncUserRoleMenuActions()

        return siteDepartmentsRoles
    }

    fun getUserByRole(roleId: UUID) =
        if (requestUtils.getSiteId() == null) listOf() else userRepository.findByRole(
            roleId,
            requestUtils.getSiteId()!!
        )
}
