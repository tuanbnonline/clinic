package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.payload.BaseResponse
import java.awt.PageAttributes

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
    fun getServiceComBoCustomerDetail(@PathVariable patientId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getServiceComBoCustomerDetail(patientId, pageable))
    }

    @GetMapping("/patient-histories")
    fun getPaymentByPatientId(@RequestParam patientId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getAllPaymentByPatientId(patientId, pageable))
    }

    @GetMapping("/export-invoice/{patientId}/{registerId}")
    fun exportInvoice(
        @PathVariable patientId: Long, @PathVariable registerId: Long?
    ): ResponseEntity<ByteArray> {
        return ResponseEntity.ok()
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=invoice.xlsx"
            )
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(feeService.exportInvoice(patientId, registerId)) // Gọi hàm xuất Excel
    }


}