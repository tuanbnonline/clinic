package vn.vietlife.authservice.payload.response

class LoginResponse(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val siteId: Long? = null,
    val departmentId: Long? = null,
    val userId: Long? = null,
) {

}