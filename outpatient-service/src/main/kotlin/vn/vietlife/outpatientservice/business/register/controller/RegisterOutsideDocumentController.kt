package vn.vietlife.outpatientservice.business.register.controller

import jakarta.validation.constraints.Min
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterOutsideDocumentItem
import vn.vietlife.outpatientservice.business.register.service.RegisterOutsideDocumentService
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraint
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraintList
import java.util.*

@RestController
@RequestMapping("/api/v1/register-outside-documents")
class RegisterOutsideDocumentController(
    private val registerOutsideDocumentService: RegisterOutsideDocumentService,
) {

    @GetMapping()
    fun getByRegisterId(registerId: UUID) = BaseResponse(registerOutsideDocumentService.getByRegisterId(registerId))


    @PostMapping
    fun saveRegisterOutsideDocument(
        @ModelAttribute @Validated request: RegisterOutsideDocumentItem,
    ) = BaseResponse(registerOutsideDocumentService.save(request))

    @DeleteMapping("{id}")
    fun deleteRegisterOutsideDocument(
        @PathVariable id: UUID,
    ) = BaseResponse(registerOutsideDocumentService.delete(id))

    @GetMapping("/test")
    fun test(@ModelAttribute @Validated test: Test) {
        return println("OK")
    }

    data class Test(
        @field:FileUploadConstraint
        val file: MultipartFile? = null,

        @field:FileUploadConstraintList
        val files: List<MultipartFile> = emptyList(),
        val list: List<@Min(0) Int> = emptyList(),
    )
}