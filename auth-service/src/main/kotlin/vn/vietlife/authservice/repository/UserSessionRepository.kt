package vn.vietlife.authservice.repository

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import vn.vietlife.authservice.entity.UserSession
import java.util.*

interface UserSessionRepository : JpaRepository<UserSession, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findByRefreshTokenAndRevoked(refreshToken: String, revoked: Boolean = false): UserSession?

    fun findByUserId(userId: UUID): List<UserSession>
}