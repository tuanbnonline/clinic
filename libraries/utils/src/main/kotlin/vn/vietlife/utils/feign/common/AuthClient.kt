package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody

import vn.vietlife.utils.payload.FeignResponse
import java.util.*

// P1: auth-service hợp nhất vào platform-service; contextId giữ bean tách biệt
@FeignClient(name = "platform-service", contextId = "authClient")
interface AuthClient {
    @PostMapping("/api/v1/auth/{userId}/user-credentials")
    fun saveUserCredentials(
        @PathVariable userId: UUID,
        @RequestBody data: Map<String, String?>
    ): FeignResponse<Map<String, String>>
}