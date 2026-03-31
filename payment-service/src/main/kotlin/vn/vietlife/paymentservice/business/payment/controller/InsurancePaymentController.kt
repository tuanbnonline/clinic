package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.InsurancePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.service.InsurancePaymentService
import vn.vietlife.utils.payload.BaseResponse


@RestController
@RequestMapping("/api/v1/insurance-payment")
class InsurancePaymentController(
    val insurancePaymentService: InsurancePaymentService
) {

    @GetMapping("")
    fun search(
        search: InsurancePaymentSearchModel?, pageable: Pageable
    ) = BaseResponse(insurancePaymentService.search(search, pageable))

}