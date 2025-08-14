package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee")
class FeeController(
    val feeService: FeeService
) {

    @GetMapping("/{registerId}/rs-payment")
    fun getLstRegisterServiceByRegisterId(
        @PathVariable registerId: UUID,
        statusPayment: Boolean,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.getLstRSByRegisterId(registerId, statusPayment, pageable))
    }

    @PostMapping("")
    fun saveFee(
        @RequestBody request: FeeRequest?
    ): BaseResponse {
        return BaseResponse(feeService.saveFee(request))
    }

    @PostMapping("/combo")
    fun saveFeeByCombo(
        @RequestBody request: FeeRequest?
    ): BaseResponse {
        return BaseResponse(feeService.saveFeeByCombo(request))
    }

    @GetMapping("/{registerId}")
    fun getLstFeeByRegisterId(@PathVariable registerId: UUID): BaseResponse {
        return BaseResponse(feeService.getLstFee(registerId))
    }

    @GetMapping("/transaction-history")
    fun search(
        search: TransactionHistorySearchModel?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.searchTransactionHistory(search, pageable))
    }

    @GetMapping("/fee-complete")
    fun getLstFeeComplete(
        search: RegisterCompletePaymentSearchModel?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.searchFeeComplete(search, pageable))
    }

    @GetMapping("{patientId}/service-combo")
    fun getServiceComBoCustomerDetail(@PathVariable patientId: UUID, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getServiceComBoCustomerDetail(patientId, pageable))
    }

    @GetMapping("/patient-histories")
    fun getPaymentByPatientId(@RequestParam patientId: UUID, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getAllPaymentByPatientId(patientId, pageable))
    }
}