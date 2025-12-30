package vn.vietlife.reportservice.customerlookup.history.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.history.service.CustomerRegisterHistoryService
import vn.vietlife.reportservice.customerlookup.history.dto.request.CustomerRegisterHistorySearchRequest
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer/lookup/history")
class CustomerRegisterHistoryController(val customerRegisterHistoryService: CustomerRegisterHistoryService) {

    @GetMapping()
    fun customerRegisterHistorySearch(searchModel: CustomerRegisterHistorySearchRequest, pageable: Pageable) =
        BaseResponse(customerRegisterHistoryService.customerRegisterHistorySearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun customerRegisterHistoryExport(
        searchModel: CustomerRegisterHistorySearchRequest
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(customerRegisterHistoryService.exportCustomerRegisterHistory(searchModel.normalize())))
    }
}