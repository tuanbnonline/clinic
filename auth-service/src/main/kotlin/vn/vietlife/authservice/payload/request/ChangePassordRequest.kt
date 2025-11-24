package vn.vietlife.authservice.payload.request

import java.util.*

class ChangePasswordRequest(
    val userId: UUID,
    val currentPassword: String?,
    val newPassword: String
)