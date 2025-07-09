package vn.vietlife.authservice.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.authservice.entity.UserCredential
import vn.vietlife.authservice.service.UserCredentialService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/{userId}/user-credentials")
class UserCredentialController(private val userCredentialService: UserCredentialService) {

    @PostMapping("")
    fun create(@PathVariable userId: Long, @RequestBody userCredential: UserCredential) =
        BaseResponse(userCredentialService.saveUserCredential(userId, userCredential))

}