package vn.vietlife.authservice.service

import jakarta.annotation.PostConstruct
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import vn.vietlife.authservice.constants.UserConstants.Companion.ADMINISTRATOR_PASSWORD
import vn.vietlife.authservice.constants.UserConstants.Companion.ADMINISTRATOR_USERNAME
import vn.vietlife.authservice.constants.UserStatus
import vn.vietlife.authservice.entity.User
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.repository.UserCredentialRepository
import vn.vietlife.authservice.repository.UserRepository

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userCredentialRepository: UserCredentialRepository,
    private val passwordEncoder: PasswordEncoder
) : UserDetailsService {

    fun findByUsername(username: String, status: UserStatus? = UserStatus.ACTIVE) =
        userCredentialRepository.findByUsername(username, status)

    fun existByUsername(username: String) = userCredentialRepository.existByUsername(username)

    @PostConstruct
    fun initAdministratorUser() {
        val administrator = findByUsername("administrator", null)
        if (administrator == null) {
            var administratorUser = User().initAdministrator()
            administratorUser = userRepository.save(administratorUser)
            val administratorCredential = UserCredential(
                userId = administratorUser.id!!, username = ADMINISTRATOR_USERNAME, password = passwordEncoder.encode(
                    ADMINISTRATOR_PASSWORD
                )
            )
            userCredentialRepository.save(administratorCredential)
        }
    }

    override fun loadUserByUsername(username: String?): UserDetails {
        require(!username.isNullOrBlank()) { "Username must not be null or blank" }
        return findByUsername(username) ?: throw UsernameNotFoundException("User not found with username: $username")
    }
}