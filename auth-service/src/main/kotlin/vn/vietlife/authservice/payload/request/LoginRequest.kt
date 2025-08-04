package vn.vietlife.authservice.payload.request

class LoginRequest(
    val username: String,
    val password: String,
    val siteId: Long?,
    val departmentId: Long?
) {
}