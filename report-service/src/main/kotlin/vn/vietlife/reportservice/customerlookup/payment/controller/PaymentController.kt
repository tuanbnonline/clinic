package vn.vietlife.reportservice.customerlookup.payment.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.payment.dto.request.PaymentSearchRequest
import vn.vietlife.reportservice.customerlookup.payment.service.PaymentService
import vn.vietlife.utils.payload.BaseResponse

@RestController("customerLookupPaymentController")
@RequestMapping("/api/v1/report/customer/lookup/payment")
class PaymentController(val paymentService: PaymentService) {

    @GetMapping()
    fun paymentSearch(searchModel: PaymentSearchRequest, pageable: Pageable) =
        BaseResponse(paymentService.paymentSearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun paymentExport(
        searchModel: PaymentSearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(paymentService.paymentExport(searchModel.normalize())))
    }
}
