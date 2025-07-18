package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee")
class FeeController(
    val feeService: FeeService
) {

    @GetMapping("/{registerId}/rs-payment")
    fun getLstRegisterServiceByRegisterId(
        @PathVariable registerId: Long,
        statusPayment: Boolean,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.getLstRSByRegisterId(registerId, statusPayment, pageable))
    }

    @PostMapping("/register-service")
    fun saveFeeByRegisterService(
        @RequestBody request: FeeRequest?
    ): BaseResponse {
        return BaseResponse(feeService.saveFeeByRegisterService(request))
    }

    //    @PostMapping("/combo")
//    fun saveFeeByCombo(
//        @RequestBody dto: ServiceComBoCustomerRequest?
//    ): BaseResponse {
//        return BaseResponse(feeService.saveFeeByCombo(dto))
//    }
    @PostMapping("/combo")
    fun saveFeeByCombo(
        @RequestBody lstDTO: List<RegisterServiceResponseDTO>?
    ): BaseResponse {
        return BaseResponse(feeService.saveFeeByCombo(lstDTO))
    }

    @GetMapping("/{registerId}")
    fun getLstFeeByRegisterId(@PathVariable registerId: Long): BaseResponse {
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
    fun getRegisterServiceByServiceComBoCustomer(@PathVariable patientId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getRegisterServiceByServiceComBoCustomer(patientId, pageable))
    }

    @GetMapping("/patient-histories")
    fun getPaymentByPatientId(@RequestParam patientId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getAllPaymentByPatientId(patientId, pageable))
    }
}