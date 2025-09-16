package vn.vietlife.authservice.service

import jakarta.annotation.PostConstruct
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import vn.vietlife.authservice.entity.User
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.payload.response.DepartmentCategoryProjection
import vn.vietlife.authservice.payload.response.LoginValidateResponse
import vn.vietlife.authservice.payload.response.SiteCategoryProjection
import vn.vietlife.authservice.repository.UserCredentialRepository
import vn.vietlife.authservice.repository.UserRepository
import vn.vietlife.core.constant.user.UserConstants.Companion.ADMINISTRATOR_PASSWORD
import vn.vietlife.core.constant.user.UserConstants.Companion.ADMINISTRATOR_USERNAME
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userCredentialRepository: UserCredentialRepository,
    private val passwordEncoder: PasswordEncoder
) : UserDetailsService {
    @PostConstruct
    private fun initAdministratorUser() {
        val administrator = findUserDetail(ADMINISTRATOR_USERNAME, null)
        if (administrator == null) {
            var administratorUser = User().initAdministrator()
            administratorUser = userRepository.save(administratorUser)
            val administratorCredential = UserCredential(
                userId = administratorUser.id!!, username = ADMINISTRATOR_USERNAME, password = passwordEncoder.encode(
                    ADMINISTRATOR_PASSWORD
                )
            )
            userCredentialRepository.save(administratorCredential)
        }
    }

    fun findByUserId(userId: UUID) = userRepository.findByIdAndStatus(userId)

    fun findUserDetail(username: String, status: UserStatus? = UserStatus.ACTIVE) =
        userCredentialRepository.findUserDetail(username, status)

    fun findUserDetail(userId: UUID, status: UserStatus? = UserStatus.ACTIVE) =
        userCredentialRepository.findUserDetail(userId, status)

    fun existByUsername(username: String) = userCredentialRepository.existByUsername(username)

    fun findUserCredential(username: String): UserCredential? = userCredentialRepository.findByUsername(username)

    override fun loadUserByUsername(username: String?): UserDetails {
        require(!username.isNullOrBlank()) { "Username must not be null or blank" }
        return findUserDetail(username) ?: throw UsernameNotFoundException("User not found with username: $username")
    }

    fun findUserSiteDepartmentStorage(userId: UUID?): LoginValidateResponse? {
        if (userId == null) {
            return null
        }

        val siteDepartments = userRepository.findUserSiteDepartment(userId)
        val siteMap = LinkedHashMap<UUID, SiteCategoryProjection>()
        val departments = mutableListOf<DepartmentCategoryProjection>()

        for (siteDepartment in siteDepartments) {
            val siteId = siteDepartment.getSiteId()
            if (!siteMap.containsKey(siteId)) {
                siteMap[siteId] = object : SiteCategoryProjection {
                    override fun getId() = siteDepartment.getSiteId()
                    override fun getCode() = siteDepartment.getSiteCode()
                    override fun getName() = siteDepartment.getSiteName()
                }
            }

            val deptId = siteDepartment.getDepartmentId()
            departments.add(object : DepartmentCategoryProjection {
                override fun getId(): UUID = deptId
                override fun getCode() = siteDepartment.getDepartmentCode()
                override fun getName() = siteDepartment.getDepartmentName()
                override fun getParentId() = siteDepartment.getDepartmentParentId()
                override fun getSiteId() = siteDepartment.getDepartmentSiteId()
            })
        }

        val storages = userRepository.findUserStorages(userId)

        return LoginValidateResponse(
            userId = userId,
            sites = siteMap.values.toList(),
            departments = departments,
            storages = storages
        )
    }
}