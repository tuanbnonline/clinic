package vn.vietlife.paymentservice.business.payment.controller

import FeeCashOtherRequest
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel
import vn.vietlife.paymentservice.business.payment.service.FeeCashOtherService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-cash-other")
class FeeCashOtherController(
    val feeCashOtherService: FeeCashOtherService
) {

    @PostMapping("")
    fun saveFeeCashOther(
        @RequestBody feeCashOtherRequest: FeeCashOtherRequest?
    ): BaseResponse {
        return BaseResponse(feeCashOtherService.saveFeeCashOther(feeCashOtherRequest))
    }

    @GetMapping("")
    fun search(
        search: FeeCashOtherSearchModel, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeCashOtherService.search(search, pageable))
    }
}