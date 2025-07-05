package vn.vietlife.authservice.service

import org.springframework.stereotype.Service
import vn.vietlife.authservice.entity.UserSession
import vn.vietlife.authservice.repository.UserSessionRepository

@Service
class UserSessionService(
    private val userSessionRepository: UserSessionRepository
) {
    fun saveUserSession(userSession: UserSession) = userSessionRepository.save(userSession)
    fun findByRefreshToken(refreshToken: String) = userSessionRepository.findByRefreshToken(refreshToken)

    fun revokedSession(refreshToken: String) {
        val userSession = userSessionRepository.findByRefreshToken(refreshToken)
        if (userSession != null) {
            userSession.revoked = true
            userSessionRepository.save(userSession)
        }
    }
}