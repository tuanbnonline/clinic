package vn.vietlife.authservice.payload.request

import java.util.*

class LoginRequest(
    val username: String,
    val password: String,
    val siteId: UUID?,
    val departmentId: UUID?
) {
}