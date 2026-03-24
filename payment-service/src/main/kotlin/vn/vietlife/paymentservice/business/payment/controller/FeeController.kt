package vn.vietlife.paymentservice.business.payment.controller

import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.SearchMedicalHistoryFeeRequest
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.payload.BaseResponse
import java.time.LocalDate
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

    @GetMapping("/by-register/rs-payment")
    fun getLstRegisterServiceByRegister(
        searchModel: SearchMedicalHistoryFeeRequest,
        pageable: Pageable
    ) = BaseResponse(feeService.getLstRSByRegister(searchModel, pageable))

    @PostMapping("")
    fun saveFee(
        @Valid @RequestBody request: FeeRequest?
    ) = BaseResponse(feeService.saveFee(request))

    @PostMapping("combo")
    fun saveFeeByCombo(
        @Valid @RequestBody request: FeeRequest?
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

    @GetMapping("fee-complete/by-status-and-fee-date")
    fun getAllFeeCompleteByFeeStatusAndFeeDate(
        @RequestParam feeStatus: Int?,
        @RequestParam feeDate: LocalDate?
    ) = BaseResponse(feeService.getAllFeeCompleteByFeeStatusAndFeeDate(feeStatus, feeDate))

    @GetMapping("info-buyer/{feeId}")
    fun getInfoBuyerByFeeId(
        @PathVariable feeId: UUID
    ) = BaseResponse(feeService.getInfoBuyerByFeeId(feeId))

    @PostMapping("{invoiceHeaderId}/publish")
    fun publishInvoice(
        @PathVariable invoiceHeaderId: UUID,
    ) = BaseResponse(feeService.publishInvoice(invoiceHeaderId))

    @GetMapping("/export")
    fun export(
        search: RegisterCompletePaymentSearchModel?,
        response: HttpServletResponse
    ) = BaseResponse(feeService.exportJdbcStreaming(response, search))

    @GetMapping("/register-service")
    fun getFeeByRegisterServiceId(
        @RequestParam registerServiceId: UUID?,
    ) = BaseResponse(feeService.getFeeByRegisterServiceId(registerServiceId))

    @GetMapping("/by-register/rs-payment/export")
    fun exportRegisterServiceByRegister(
        searchModel: SearchMedicalHistoryFeeRequest,
        response: HttpServletResponse
    ) = feeService.exportJdbcStreamingRegisterServiceByRegister(searchModel, response)
}