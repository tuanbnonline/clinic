package vn.vietlife.authservice.payload.response

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import vn.vietlife.authservice.constants.UserLocale
import vn.vietlife.authservice.constants.UserStatus
import vn.vietlife.authservice.constants.UserType
import vn.vietlife.authservice.entity.User
import vn.vietlife.authservice.entity.UserCredential

class AuthenticatedUserDetails(
    val userId: Long? = null,
    val _username: String? = null,
    val _password: String? = null,
    val userType: UserType? = null,
    val status: UserStatus? = null,
    val locale: UserLocale? = null,
    var siteId: Long? = null,
    var departmentId: Long? = null,
) : UserDetails {
    constructor(user: User, userCredential: UserCredential) : this(
        userId = user.id,
        _username = userCredential.username,
        _password = userCredential.password,
        userType = user.userType,
        status = user.status,
        locale = user.locale,
        siteId = null,
        departmentId = null
    )

    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
        return mutableListOf(SimpleGrantedAuthority(userType?.name))
    }

    override fun getPassword(): String {
        return _password ?: ""
    }

    override fun getUsername(): String {
        return _username ?: ""
    }

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = status == UserStatus.LOCKED

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = status == UserStatus.ACTIVE

}