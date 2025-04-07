package vn.vietlife.registerservice.business.register.controller

import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.minio.services.FileService
import vn.vietlife.registerservice.business.register.dto.RegisterDTO
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/register")
class RegisterController(
    private val fileService: FileService
) {
    @PostMapping("/upload")
    fun upload(@ModelAttribute registerDTO: RegisterDTO): BaseResponse {
        val res = fileService.uploadFiles("test", arrayOf(registerDTO.file!!))
        return BaseResponse(res)
    }
}