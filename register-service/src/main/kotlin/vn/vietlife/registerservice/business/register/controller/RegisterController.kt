package vn.vietlife.registerservice.business.register.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.minio.services.FileService
import vn.vietlife.registerservice.business.register.dto.RegisterDTO
import vn.vietlife.registerservice.business.register.service.RegisterService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/register")
class RegisterController(
    private val fileService: FileService,
    private val registerService: RegisterService
) {
    @PostMapping
    fun register(
        @RequestPart("data") registerDTO: RegisterDTO,
        @RequestPart("avatar") avatar: MultipartFile?
    ): BaseResponse {
        return BaseResponse(registerService.register(dto = registerDTO, avatar = avatar))
    }
}