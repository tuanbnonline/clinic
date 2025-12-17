package vn.vietlife.reportservice.customerlookup.voucher.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.voucher.dto.request.VoucherSearchRequest
import vn.vietlife.reportservice.customerlookup.voucher.service.VoucherService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/customer/lookup/voucher")
class VoucherController(val voucherService: VoucherService) {

    @GetMapping()
    fun voucherSearch(searchModel: VoucherSearchRequest, pageable: Pageable) =
        BaseResponse(voucherService.voucherSearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun voucherExport(
        searchModel: VoucherSearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(voucherService.voucherExport(searchModel.normalize())))
    }
}