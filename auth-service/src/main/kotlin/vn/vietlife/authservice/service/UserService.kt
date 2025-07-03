package vn.vietlife.authservice.service

import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import vn.vietlife.authservice.repository.UserCredentialRepository
import vn.vietlife.authservice.repository.UserRepository

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userCredentialRepository: UserCredentialRepository
) : UserDetailsService {
    fun findByUsername(username: String) = userCredentialRepository.findByUsername(username)

    override fun loadUserByUsername(username: String?): UserDetails {
        require(!username.isNullOrBlank()) { "Username must not be null or blank" }
        return findByUsername(username) ?: throw UsernameNotFoundException("User not found with username: $username")
    }
}