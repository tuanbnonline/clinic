package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee")
class FeeController(
    val feeService: FeeService
) {

    @GetMapping("/{registerId}/rs-payment")
    fun getLstRegisterServiceByPatientId(@PathVariable registerId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getLstRSByPatientIdAndRegisterId(registerId, pageable))
    }

    @PostMapping("")
    fun saveFee(
        @RequestBody lstDTO: List<RegisterServiceResponseDTO>?
    ): BaseResponse {
        return BaseResponse(feeService.saveFee(lstDTO))
    }

    @GetMapping("/{registerId}")
    fun getLstFeeByRegisterId(@PathVariable registerId: Long): BaseResponse {
        return BaseResponse(feeService.getLstFee(registerId))
    }

    @GetMapping("/fee-detail/{feeId}")
    fun getLstFeeDetailByFeeId(@PathVariable feeId: Long): BaseResponse {
        return BaseResponse(feeService.getLstFeeDetailByFeeId(feeId))
    }

    @GetMapping("")
    fun search(
        search: TransactionHistorySearchModel?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.search(search, pageable))
    }
}