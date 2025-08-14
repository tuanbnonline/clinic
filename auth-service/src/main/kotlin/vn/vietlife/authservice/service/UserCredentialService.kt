package vn.vietlife.authservice.service

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.repository.UserCredentialRepository
import java.util.*

@Service
class UserCredentialService(
    private val userCredentialRepository: UserCredentialRepository,
    private val passwordEncoder: PasswordEncoder
) {
    fun findByUserId(userId: UUID): UserCredential? = userCredentialRepository.findByUserId(userId)
    fun findUserCredential(username: String): UserCredential? = userCredentialRepository.findByUsername(username)
    fun saveUserCredential(userCredential: UserCredential) = userCredentialRepository.save(userCredential)

    fun saveUserCredential(userId: UUID, userCredential: UserCredential): UserCredential {
        var savedUserCredential = userCredentialRepository.findByUserId(userId)
        val password = passwordEncoder.encode(userCredential.password)
        if (savedUserCredential != null) {
            savedUserCredential.username = userCredential.username
        } else {
            savedUserCredential = userCredential
            savedUserCredential.userId = userId
        }
        savedUserCredential.password = password
        return userCredentialRepository.save(savedUserCredential)
    }
}