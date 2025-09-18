package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.config.FeignConfig
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(name = "auth-service", configuration = [FeignConfig::class])
interface AuthClient {
    @PostMapping("/api/v1/{userId}/user-credentials")
    fun saveUserCredentials(
        @PathVariable userId: UUID,
        @RequestBody data: Map<String, String?>
    ): FeignResponse<Map<String, String>>
}