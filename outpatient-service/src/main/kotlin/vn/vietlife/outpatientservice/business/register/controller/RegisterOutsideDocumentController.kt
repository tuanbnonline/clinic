package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterOutsideDocumentItem
import vn.vietlife.outpatientservice.business.register.service.RegisterOutsideDocumentService
import vn.vietlife.utils.payload.BaseResponse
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

}