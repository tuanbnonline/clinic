package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.payment.FeeStatus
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
    ) = BaseResponse(feeService.getLstRSByRegisterId(registerId, statusPayment, pageable))

    @PostMapping("")
    fun saveFee(
        @RequestBody request: FeeRequest?
    ) = BaseResponse(feeService.saveFee(request))

    @PostMapping("combo")
    fun saveFeeByCombo(
        @RequestBody request: FeeRequest?
    ) = BaseResponse(feeService.saveFeeByCombo(request))

    @GetMapping("")
    fun getLstFeeByRegisterIdOrComboId(
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?
    ) = BaseResponse(feeService.getLstFeeByRegisterIdOrComboId(registerId, serviceComboCustomerId))

    @GetMapping("transaction-history")
    fun search(
        search: TransactionHistorySearchModel?, pageable: Pageable
    ) = BaseResponse(feeService.searchTransactionHistory(search, pageable))

    @GetMapping("fee-complete")
    fun getLstFeeComplete(
        search: RegisterCompletePaymentSearchModel?, pageable: Pageable
    ) = BaseResponse(feeService.searchFeeComplete(search, pageable))

    @GetMapping("{serviceComboCustomerId}/service-combo")
    fun getServiceComBoCustomer(
        @PathVariable serviceComboCustomerId: UUID,
        @RequestParam paymentStatus: FeeStatus?,
        pageable: Pageable
    ) = BaseResponse(feeService.getServiceComBoCustomer(serviceComboCustomerId, paymentStatus, pageable))

    @GetMapping("/patient-histories")
    fun getPaymentByPatientId(@RequestParam patientId: UUID, pageable: Pageable) =
        BaseResponse(feeService.getAllPaymentByPatientId(patientId, pageable))

//    @GetMapping("/export-invoice/{feeId}")
//    fun exportInvoice(
//        @PathVariable feeId: UUID, @RequestParam registerId: UUID?, @RequestParam serviceComboCustomerId: UUID?
//    ): ResponseEntity<ByteArray> {
//        return ResponseEntity.ok()
//            .header(
//                HttpHeaders.CONTENT_DISPOSITION,
//                "attachment; filename=invoice.xlsx"
//            )
//            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
//            .body(feeService.exportTransactionHistory(feeId, registerId, serviceComboCustomerId))
//    }

    @GetMapping("/export-invoice/{feeId}")
    fun exportInvoice(
        @PathVariable feeId: UUID,
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?
    ): ResponseEntity<ByteArray> {
        // 1. Lấy PDF bytes trực tiếp từ service
        val pdfBytes = feeService.exportTransactionHistory(feeId, registerId, serviceComboCustomerId)

        // 2. Trả về ResponseEntity
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @GetMapping("fee-complete/{feeStatus}")
    fun getAllFeeCompleteByFeeStatus(
        @PathVariable feeStatus: Number
    ) = BaseResponse(feeService.getAllFeeCompleteByFeeStatus(feeStatus))

}