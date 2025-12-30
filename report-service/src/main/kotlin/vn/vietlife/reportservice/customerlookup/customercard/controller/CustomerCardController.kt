package vn.vietlife.reportservice.customerlookup.customercard.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.customercard.dto.request.CustomerCardSearchRequest
import vn.vietlife.reportservice.customerlookup.customercard.service.CustomerCardService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer/lookup/customer-card")
class CustomerCardController(val customerCardService: CustomerCardService) {

    @GetMapping()
    fun customerCardSearch(searchModel: CustomerCardSearchRequest, pageable: Pageable) =
        BaseResponse(customerCardService.customerCardSearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun customerCardExport(
        searchModel: CustomerCardSearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(customerCardService.customerCardExport(searchModel.normalize())))
    }
}