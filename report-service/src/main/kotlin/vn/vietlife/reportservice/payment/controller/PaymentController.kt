package vn.vietlife.reportservice.payment.controller

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.reportservice.payment.dto.PrintFee
import vn.vietlife.reportservice.payment.service.PaymentService
import java.util.*

@RestController
@RequestMapping("/api/v1/payment/print")
class PaymentController(
    private val paymentService: PaymentService
) {

    @PostMapping("discount/{discountId}")
    fun printDiscount(@PathVariable discountId: UUID): ResponseEntity<ByteArray> {
        // 1. Lấy PDF bytes trực tiếp từ service
        val pdfBytes = paymentService.printDiscount(discountId)

        // 2. Trả về ResponseEntity
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=discount.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("advance/{feeAdvanceId}")
    fun printFeeAdvance(@PathVariable feeAdvanceId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeAdvance(feeAdvanceId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=advance.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee/{feeId}")
    fun printFee(
        @PathVariable feeId: UUID,
        @RequestBody request: PrintFee?,
    ): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFee(feeId, request?.registerId, request?.serviceComboCustomerId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=fee.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @PostMapping("fee-return/{feeReturnId}")
    fun printFeeReturn(@PathVariable feeReturnId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeReturn(feeReturnId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=return.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

}