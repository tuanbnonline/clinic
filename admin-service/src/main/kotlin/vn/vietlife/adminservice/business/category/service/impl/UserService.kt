package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.response.UserDTO
import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.adminservice.business.category.exception.UserNotFoundException
import vn.vietlife.adminservice.business.category.exception.UserValidateException
import vn.vietlife.adminservice.business.category.repository.UserRepository
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.string.StringFormat

@Service
class UserService(
    private val userRepository: UserRepository,
) {
    fun search(userTitle: String?, employeeName: String?, status: UserStatus?, pageable: Pageable): Page<UserDTO> {
        val userTitleQuery = StringFormat.addWildcards(userTitle)
        val employeeNameQuery = StringFormat.addWildcards(employeeName)

        return userRepository.search(userTitleQuery, employeeNameQuery, status?.name, pageable)
    }

    fun create(user: User): User {
        if (user.employeeId != null && userRepository.existsByEmployeeIdAndStatusNot(user.employeeId)) {
            throw UserValidateException("employeeAssigned", "Employee already assigned")
        }
        return userRepository.save(user)
    }

    fun update(userId: Long, user: User): User {
        val savedUser = getById(userId)

        if (savedUser.employeeId != user.employeeId && user.employeeId != null && userRepository.existsByEmployeeIdAndStatusNot(
                user.employeeId
            )
        ) {
            throw UserValidateException("employeeAssigned", "Employee already assigned")
        }
        user.id = userId
        return userRepository.save(user)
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
