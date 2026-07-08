package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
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

    @GetMapping("detail/{id}")
    fun getDetailById(
        @PathVariable id: UUID
    ) = BaseResponse(paracliResultTemplateService.getDetailById(id))

    @GetMapping("/{code}/detail")
    fun findDetailByCode(@PathVariable code: String) =
        BaseResponse(paracliResultTemplateService.findDetailByResultTemplateCode(code))


    // QC-CRUD #12: khai báo consumes multipart tường minh để OpenAPI sinh docs đúng
    // (trước đây docs ghi application/json, client theo docs sẽ nhận 500 parse multipart)
    @PostMapping(consumes = [org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE])
    fun create(
        @RequestPart param: CreateOrUpdateParacliResultTemplateRequest,
        @RequestPart(required = false) attachFiles: List<MultipartFile>?
    ) = BaseResponse(paracliResultTemplateService.create(param, attachFiles))


    @PutMapping("/{id}", consumes = [org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE])
    fun update(
        @PathVariable id: UUID,
        @RequestPart param: CreateOrUpdateParacliResultTemplateRequest,
        @RequestPart(required = false) attachFiles: List<MultipartFile>?
    ) = BaseResponse(paracliResultTemplateService.update(id, param, attachFiles))


    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(paracliResultTemplateService.delete(id))

    @GetMapping("/{serviceId}/get-by-service")
    fun findByServiceId(@PathVariable serviceId: UUID) =
        BaseResponse(paracliResultTemplateService.findAllByServiceId(serviceId))
}

