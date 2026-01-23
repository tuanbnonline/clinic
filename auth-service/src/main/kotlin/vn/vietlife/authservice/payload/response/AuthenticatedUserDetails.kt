package vn.vietlife.authservice.payload.response

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import vn.vietlife.authservice.entity.User
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import vn.vietlife.utils.feign.dto.response.UserSiteMenuFeignResponse
import java.util.*

class AuthenticatedUserDetails(
    val userId: UUID? = null,
    val _username: String? = null,
    val _password: String? = null,
    val fullName: String? = null,
    val avatar: String? = null,
    val userType: UserType? = null,
    val status: UserStatus? = null,
    val locale: UserLocale? = null,
    val employeeId: UUID? = null,
    var siteId: UUID? = null,
    var departmentId: UUID? = null,
) : UserDetails {
    constructor(user: User, userCredential: UserCredential) : this(
        userId = user.id,
        _username = userCredential.username,
        _password = userCredential.password,
        fullName = user.userTitle,
        avatar = user.avatar,
        userType = user.userType,
        status = user.status,
        locale = user.locale,
        employeeId = user.employeeId,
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

    fun toUserLoginResponse(
        userMenu: UserSiteMenuFeignResponse?,
        siteName: String? = null,
        departmentName: String? = null,
        storageId: UUID? = null,
        storageName: String? = null
    ): UserLoginResponse {
        return UserLoginResponse(
            userId = userId!!,
            username = username,
            fullName = fullName,
            avatar = avatar,
            locale = locale?.value,
            employeeId = employeeId,
            siteId = siteId,
            siteCode = userMenu?.siteCode,
            siteName = siteName,
            departmentId = departmentId,
            departmentName = departmentName,
            storageId = storageId,
            storageName = storageName
        )
    }
}