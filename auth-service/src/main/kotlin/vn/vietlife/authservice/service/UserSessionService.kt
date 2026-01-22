package vn.vietlife.authservice.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.authservice.entity.UserSession
import vn.vietlife.authservice.exception.UserSessionNotFoundException
import vn.vietlife.authservice.repository.UserSessionRepository
import java.util.*

@Service
class UserSessionService(
    private val userSessionRepository: UserSessionRepository
) {
    fun saveUserSession(userSession: UserSession): UserSession = userSessionRepository.save(userSession)

    @Transactional
    fun findByRefreshToken(refreshToken: String) = userSessionRepository.findByRefreshTokenAndRevoked(refreshToken)

    fun getById(sessionId: UUID): UserSession = userSessionRepository.findById(sessionId).orElseThrow {
        UserSessionNotFoundException(
            "sessionNotFound", "SessionId $sessionId not found"
        )
    }

    @Transactional
    fun revokedSession(refreshToken: String) {
        val userSession = findByRefreshToken(refreshToken)
        if (userSession != null) {
            userSession.revoked = true
            userSession.revokedType = "LOGOUT"
            userSessionRepository.save(userSession)
        }
    }

    fun revokeByUserId(userId: UUID, revokedType: String) {
        userSessionRepository.saveAll(userSessionRepository.findByUserId(userId).onEach {
            it.revoked = true
            it.revokedType = revokedType
        })
    }
}