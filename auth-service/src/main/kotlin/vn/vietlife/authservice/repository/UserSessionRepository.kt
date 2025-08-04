package vn.vietlife.authservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.authservice.entity.UserSession

interface UserSessionRepository : JpaRepository<UserSession, Long> {
    fun findByRefreshTokenAndRevoked(refreshToken: String, revoked: Boolean = false): UserSession?
}