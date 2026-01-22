package vn.vietlife.authservice.service

import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.authservice.entity.User
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.exception.UserCredentialDuplicateCodeException
import vn.vietlife.authservice.exception.UserCredentialNotFoundException
import vn.vietlife.authservice.exception.UserCredentialValidateException
import vn.vietlife.authservice.exception.UserNotFoundException
import vn.vietlife.authservice.payload.request.ChangePasswordRequest
import vn.vietlife.authservice.payload.response.DepartmentCategoryProjection
import vn.vietlife.authservice.payload.response.LoginValidateResponse
import vn.vietlife.authservice.payload.response.SiteCategoryProjection
import vn.vietlife.authservice.repository.UserCredentialRepository
import vn.vietlife.authservice.repository.UserRepository
import vn.vietlife.authservice.repository.UserSessionRepository
import vn.vietlife.core.constant.user.UserConstants.Companion.ADMINISTRATOR_PASSWORD
import vn.vietlife.core.constant.user.UserConstants.Companion.ADMINISTRATOR_USERNAME
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.validator.commons.PasswordValidator
import java.util.*

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userCredentialRepository: UserCredentialRepository,
    private val passwordEncoder: PasswordEncoder,
    private val userSessionRepository: UserSessionRepository
) : UserDetailsService {
    @Value("\${jwt.minPasswordLength}")
    val minPasswordLength: Int = 8

    @Value("\${jwt.maxPasswordLength}")
    val maxPasswordLength: Int = 64

    @Value("\${jwt.allowPasswordSpecialCharacters}")
    val allowCharacters: String = "@#$%^&+=!?.*_-"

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

    fun findByUserId(userId: UUID) =
        userRepository.findByIdAndStatus(userId) ?: throw UserNotFoundException("userNotFound", "User not found")

    fun findUserDetail(username: String, status: UserStatus? = UserStatus.ACTIVE) =
        userCredentialRepository.findUserDetail(username, status)

    fun findUserDetail(userId: UUID, status: UserStatus? = UserStatus.ACTIVE) =
        userCredentialRepository.findUserDetail(userId, status)

    fun existByUsername(username: String) = userCredentialRepository.existByUsername(username)

    override fun loadUserByUsername(username: String?): UserDetails {
        require(!username.isNullOrBlank()) { "Username must not be null or blank" }
        return findUserDetail(username) ?: throw UsernameNotFoundException("User not found with username: $username")
    }

    @Transactional
    fun changePassword(changePasswordRequest: ChangePasswordRequest) {
        val userId = changePasswordRequest.userId
        val currentPassword = changePasswordRequest.currentPassword
        val newPassword = changePasswordRequest.newPassword

        val user = findByUserId(userId)
        val userCredential = userCredentialRepository.findByUserId(user.id!!)
            ?: throw UserCredentialNotFoundException("userCredentialNotFound", "User credential not found")

        if (!passwordEncoder.matches(currentPassword, userCredential.password)) {
            throw UserCredentialValidateException("passwordNotMatch", "Passwords do not match")
        }

        if (currentPassword == newPassword) {
            throw UserCredentialDuplicateCodeException(
                "newPasswordNotSame",
                "New password do not allow same old password"
            )
        }

        val validateErrors =
            PasswordValidator.validatePassword(newPassword, minPasswordLength, maxPasswordLength, allowCharacters)
        if (validateErrors.isNotEmpty()) {
            throw UserCredentialValidateException("newPasswordInvalid", validateErrors.joinToString("\n"))
        }

        userSessionRepository.saveAll(userSessionRepository.findByUserId(userId).onEach {
            it.revoked = true
            it.revokedType = "CHANGE_PASSWORD"
        })

        userCredential.password = passwordEncoder.encode(newPassword)
        userCredentialRepository.save(userCredential)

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

    @Transactional
    fun changePasswordByOther(changePasswordRequest: ChangePasswordRequest) {
        val userId = changePasswordRequest.userId
        val newPassword = changePasswordRequest.newPassword

        val user = findByUserId(userId)
        val userCredential = userCredentialRepository.findByUserId(user.id!!)
            ?: throw UserCredentialNotFoundException("userCredentialNotFound", "Người dùng không tồn tại")

        if (passwordEncoder.matches(newPassword, userCredential.password)) {
            throw UserCredentialDuplicateCodeException(
                "newPasswordNotSame",
                "Mật khẩu mới không được trùng mật khẩu cũ"
            )
        }

        val validateErrors =
            PasswordValidator.validatePassword(newPassword, minPasswordLength, maxPasswordLength, allowCharacters)
        if (validateErrors.isNotEmpty()) {
            throw UserCredentialValidateException("newPasswordInvalid", validateErrors.joinToString("\n"))
        }

        userSessionRepository.saveAll(userSessionRepository.findByUserId(userId).onEach {
            it.revoked = true
            it.revokedType = "ADMIN_CHANGE_PASSWORD"
        })

        userCredential.password = passwordEncoder.encode(newPassword)
        userCredentialRepository.save(userCredential)

    }
}