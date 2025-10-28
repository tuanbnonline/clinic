package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.paraclinicalservice.business.dto.request.CreateOrUpdateParacliResultTemplateRequest
import vn.vietlife.paraclinicalservice.business.dto.request.ParacliResultTemplateSearchRequest
import vn.vietlife.paraclinicalservice.business.service.ParacliResultTemplateService
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/paracli-result-template")
class ParacliResultTemplateController(
    private val paracliResultTemplateService: ParacliResultTemplateService
) {

    @GetMapping("/search")
    fun search(
        request: ParacliResultTemplateSearchRequest,
        pageable: Pageable,
    ) = BaseResponse(paracliResultTemplateService.search(request, pageable))

    @GetMapping("/{code}/detail")
    fun findDetailByCode(@PathVariable code: String) =
        BaseResponse(paracliResultTemplateService.findDetailByCode(code))

    @PostMapping
    fun create(
        @RequestPart param: CreateOrUpdateParacliResultTemplateRequest,
        @RequestPart(required = false) attachFiles: List<MultipartFile>?
    ) = BaseResponse(paracliResultTemplateService.create(param, attachFiles))


    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @RequestPart param: CreateOrUpdateParacliResultTemplateRequest,
        @RequestPart(required = false) attachFiles: List<MultipartFile>?
    ) = BaseResponse(paracliResultTemplateService.update(id, param, attachFiles))


    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(paracliResultTemplateService.delete(id))
}

