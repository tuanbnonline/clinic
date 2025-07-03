package vn.vietlife.authservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.security.core.userdetails.UserDetails
import vn.vietlife.authservice.entity.UserCredential

interface UserCredentialRepository : JpaRepository<UserCredential, Long> {
    @Query(
        """
        SELECT new vn.vietlife.authservice.payload.response.AuthenticatedUserDetails(u, uc) 
        FROM UserCredential uc 
            JOIN User u ON uc.userId = u.id AND u.status = :status
        WHERE uc.username = :username
    """
    )
    fun findByUsername(username: String): UserDetails?
}