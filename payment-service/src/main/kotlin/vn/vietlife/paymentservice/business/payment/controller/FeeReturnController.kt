package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnRequest
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnSearchModel
import vn.vietlife.paymentservice.business.payment.service.FeeReturnService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-return")
class FeeReturnController(
    val feeReturnService: FeeReturnService
) {

    @GetMapping("/{patientId}/by-register-or-combo")
    fun getLstFRByRegisterIdOrServiceComboCustomerId(
        @PathVariable patientId: UUID,
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?,
    ): BaseResponse {
        return BaseResponse(feeReturnService.getLstFRByRegisterIdOrServiceComboCustomerId(patientId, registerId, serviceComboCustomerId))
    }

    @GetMapping("/{patientId}/{serviceComboCustomerId}/by-combo")
    fun getFeeReturnByCombo(
        @PathVariable patientId: UUID,
        @PathVariable serviceComboCustomerId: UUID
    ): BaseResponse {
        return BaseResponse(feeReturnService.getFeeReturnByCombo(patientId, serviceComboCustomerId))
    }

    @PostMapping("")
    fun saveFeeReturn(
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