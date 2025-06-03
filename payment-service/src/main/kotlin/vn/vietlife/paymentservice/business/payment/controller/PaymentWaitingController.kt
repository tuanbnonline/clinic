package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.service.PaymentWaitingService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/payment-waiting")
class PaymentWaitingController(
    private val paymentWaitingService: PaymentWaitingService
) {

    @GetMapping("")
    fun search(
        search: PaymentWaitingRequestDTO?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(paymentWaitingService.search(search, pageable))
    }

    @GetMapping("/{customerCode}")
    fun findInforPatientByCustomerCode(@PathVariable customerCode: String): BaseResponse {
        return BaseResponse(paymentWaitingService.findInforPatientByCustomerCode(customerCode))
    }

    @GetMapping("/{customerCode}/get-register-service")
    fun getLstRegisterServiceByCustomerCode(@PathVariable customerCode: String): BaseResponse {
        return BaseResponse(paymentWaitingService.getLstRegisterServiceByCustomerCode(customerCode))
    }
}