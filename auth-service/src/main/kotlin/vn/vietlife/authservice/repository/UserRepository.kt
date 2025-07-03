package vn.vietlife.authservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.authservice.constants.UserStatus
import vn.vietlife.authservice.entity.User

interface UserRepository : JpaRepository<User, Long> {
    fun existsByIdAndStatus(userId: Long, status: UserStatus = UserStatus.ACTIVE): Boolean

    fun findByIdAndStatus(id: Long, status: UserStatus = UserStatus.ACTIVE): User?
}