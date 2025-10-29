package vn.vietlife.authservice.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.service.UserCredentialService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/auth/{userId}/user-credentials")
class UserCredentialController(private val userCredentialService: UserCredentialService) {

    @PostMapping("")
    fun create(@PathVariable userId: UUID, @RequestBody userCredential: UserCredential) =
        BaseResponse(userCredentialService.saveUserCredential(userId, userCredential))

}