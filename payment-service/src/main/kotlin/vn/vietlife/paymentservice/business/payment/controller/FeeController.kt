package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.fee.FeeRequest
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.constant.FeeStatus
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

    @PostMapping("combo")
    fun saveFeeByCombo(
        @RequestBody request: FeeRequest?
    ): BaseResponse {
        return BaseResponse(feeService.saveFeeByCombo(request))
    }

    @GetMapping("")
    fun getLstFeeByRegisterIdOrComboId(
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?
    ): BaseResponse {
        return BaseResponse(feeService.getLstFeeByRegisterIdOrComboId(registerId, serviceComboCustomerId))
    }

    @GetMapping("transaction-history")
    fun search(
        search: TransactionHistorySearchModel?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.searchTransactionHistory(search, pageable))
    }

    @GetMapping("fee-complete")
    fun getLstFeeComplete(
        search: RegisterCompletePaymentSearchModel?, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.searchFeeComplete(search, pageable))
    }

    @GetMapping("{serviceComboCustomerId}/service-combo")
    fun getServiceComBoCustomer(
        @PathVariable serviceComboCustomerId: UUID,
        @RequestParam paymentStatus: FeeStatus?,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeService.getServiceComBoCustomer(serviceComboCustomerId, paymentStatus, pageable))
    }

    @GetMapping("/patient-histories")
    fun getPaymentByPatientId(@RequestParam patientId: UUID, pageable: Pageable): BaseResponse {
        return BaseResponse(feeService.getAllPaymentByPatientId(patientId, pageable))
    }

    //    @GetMapping("/export-invoice/{patientId}/{registerId}")
//    fun exportInvoice(
//        @PathVariable patientId: UUID, @PathVariable registerId: UUID?
//    ): ResponseEntity<ByteArray> {
//        return ResponseEntity.ok()
//            .header(
//                HttpHeaders.CONTENT_DISPOSITION,
//                "attachment; filename=invoice.xlsx"
//            )
//            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
//            .body(feeService.exportInvoice(patientId, registerId)) // Gọi hàm xuất Excel
//    }
    @GetMapping("/export-invoice/{feeId}")
    fun exportInvoice(
        @PathVariable feeId: UUID, @RequestParam registerId: UUID?, @RequestParam serviceComboCustomerId: UUID?
    ): ResponseEntity<ByteArray> {
        return ResponseEntity.ok()
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=invoice.xlsx"
            )
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(feeService.exportTransactionHistory(feeId, registerId, serviceComboCustomerId))
    }

//    @GetMapping("/export-invoice/{feeId}")
//    fun exportInvoice(@PathVariable feeId: UUID): ResponseEntity<ByteArray> {
//        val pdf = exportTransactionHistoryPdf(feeId)
//        return ResponseEntity.ok()
//            .header("Content-Disposition", "attachment; filename=invoice.pdf")
//            .contentType(MediaType.APPLICATION_PDF)
//            .body(pdf)
//    }


}