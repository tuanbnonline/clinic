package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.UserAccountRequest
import vn.vietlife.adminservice.business.category.dto.response.UserDTO
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.adminservice.business.category.exception.UserNotFoundException
import vn.vietlife.adminservice.business.category.exception.UserValidateException
import vn.vietlife.adminservice.business.category.repository.UserRepository
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.feign.AuthClient
import vn.vietlife.utils.string.StringFormat

@Service
class UserService(
    private val userRepository: UserRepository,
    private val authClient: AuthClient,
) {
    fun search(userTitle: String?, employeeName: String?, status: UserStatus?, pageable: Pageable): Page<UserDTO> {
        val userTitleQuery = StringFormat.addWildcards(userTitle)
        val employeeNameQuery = StringFormat.addWildcards(employeeName)

        return userRepository.search(userTitleQuery, employeeNameQuery, status?.name, pageable)
    }

    @Transactional
    fun create(userAccountRequest: UserAccountRequest): User {
        var user = userAccountRequest.toUser()
        if (user.employeeId != null && userRepository.existsByEmployeeIdAndStatusNot(user.employeeId!!)) {
            throw UserValidateException("employeeAssigned", "Employee already assigned")
        }
        user = userRepository.save(user)

        saveUserCredential(user.id!!, userAccountRequest)

        return user
    }

    fun update(userId: Long, userAccountRequest: UserAccountRequest): User {
        var user = userAccountRequest.toUser()
        val savedUser = getById(userId)

        if (savedUser.employeeId != user.employeeId && user.employeeId != null && userRepository.existsByEmployeeIdAndStatusNot(
                user.employeeId!!
            )
        ) {
            throw UserValidateException("employeeAssigned", "Employee already assigned")
        }
        user.id = userId
        user = userRepository.save(user)

        saveUserCredential(user.id!!, userAccountRequest)

        return user
    }

    private fun saveUserCredential(userId: Long, userAccountRequest: UserAccountRequest) {
        if (userAccountRequest.username != null) {
            if (userAccountRequest.password == null) {
                throw UserValidateException("passwordEmpty", "Password required")
            } else {
                authClient.saveUserCredentials(userId, userAccountRequest.toUserCredential())
            }
        }
    }

    fun getActive(status: UserStatus?) = userRepository.findByStatus(status)

    fun getById(userId: Long): User {
        return userRepository.findById(userId).orElseThrow {
            UserNotFoundException("userNotFound", "User not found")
        }
    }

    fun delete(userId: Long): User {
        val user = getById(userId)
        user.status = UserStatus.DELETED

        return userRepository.save(user)
    }
}
