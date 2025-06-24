package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnRequest
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnSearchModel
import vn.vietlife.paymentservice.business.payment.service.FeeReturnService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-return")
class FeeReturnController(
    val feeReturnService: FeeReturnService
) {

    @GetMapping("/{patientId}/{registerId}")
    fun getLstFeeReturnByPatientIdAndRegisterId(
        @PathVariable patientId: Long,
        @PathVariable registerId: Long
    ): BaseResponse {
        return BaseResponse(feeReturnService.getLstFeeReturnByPatientIdAndRegisterId(patientId, registerId))
    }

    @PostMapping("")
    fun saveFee(
        @RequestBody feeReturnRequest: FeeReturnRequest?
    ): BaseResponse {
        return BaseResponse(feeReturnService.saveFeeReturn(feeReturnRequest))
    }

    @GetMapping("")
    fun search(
        search: FeeReturnSearchModel, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeReturnService.search(search, pageable))
    }
}