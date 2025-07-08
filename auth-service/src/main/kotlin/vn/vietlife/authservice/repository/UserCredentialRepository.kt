package vn.vietlife.authservice.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.security.core.userdetails.UserDetails
import vn.vietlife.authservice.constants.UserStatus
import vn.vietlife.authservice.entity.UserCredential

interface UserCredentialRepository : JpaRepository<UserCredential, Long> {
    @Query(
        """
        SELECT new vn.vietlife.authservice.payload.response.AuthenticatedUserDetails(u, uc) 
        FROM UserCredential uc 
            JOIN User u ON uc.userId = u.id
        WHERE uc.username = :username AND (COALESCE(:status, NULL) IS NULL OR u.status = :status)
    """
    )
    fun findUserDetail(username: String, status: UserStatus? = UserStatus.ACTIVE): UserDetails?

    @Query(
        """
        SELECT new vn.vietlife.authservice.payload.response.AuthenticatedUserDetails(u, uc) 
        FROM UserCredential uc 
            JOIN User u ON uc.userId = u.id
        WHERE uc.userId = :userId AND (COALESCE(:status, NULL) IS NULL OR u.status = :status)
    """
    )
    fun findUserDetail(userId: Long, status: UserStatus? = UserStatus.ACTIVE): UserDetails?

    @Query(
        """
        SELECT COUNT(1) > 0
        FROM UserCredential uc 
            JOIN User u ON uc.userId = u.id
        WHERE uc.username = :username AND (:status IS NULL OR u.status = :status)
    """
    )
    fun existByUsername(username: String, status: UserStatus? = UserStatus.ACTIVE): Boolean

    @Query(
        """
        SELECT uc
        FROM UserCredential uc 
            JOIN User u ON uc.userId = u.id
        WHERE uc.username = :username AND (COALESCE(:status, NULL) IS NULL OR u.status = :status)
    """
    )
    fun findByUsername(username: String, status: UserStatus? = UserStatus.ACTIVE): UserCredential?

    fun findByUserId(userid: Long): UserCredential?
}