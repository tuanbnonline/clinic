package vn.vietlife.authservice.service

import org.springframework.stereotype.Service
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.repository.UserCredentialRepository

@Service
class UserCredentialService(
    private val userCredentialRepository: UserCredentialRepository,
) {
    fun findByUserId(userId: Long): UserCredential? = userCredentialRepository.findByUserId(userId)
    fun findUserCredential(username: String): UserCredential? = userCredentialRepository.findByUsername(username)
    fun saveUserCredential(userCredential: UserCredential) = userCredentialRepository.save(userCredential)
}