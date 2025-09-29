package vn.vietlife.authservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.authservice.entity.UserSession
import java.util.*

interface UserSessionRepository : JpaRepository<UserSession, UUID> {
    fun findByRefreshTokenAndRevoked(refreshToken: String, revoked: Boolean = false): UserSession?

    fun findByUserId(userId: UUID): List<UserSession>
}