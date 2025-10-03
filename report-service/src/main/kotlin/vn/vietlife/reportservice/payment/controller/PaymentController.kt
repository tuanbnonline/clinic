package vn.vietlife.reportservice.payment.controller

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.payment.service.PaymentService
import java.util.*

@RestController
@RequestMapping("/api/v1/payment/print")
class PaymentController(
    private val paymentService: PaymentService
) {

    @GetMapping("discount/{discountId}")
    fun printDiscount(@PathVariable discountId: UUID): ResponseEntity<ByteArray> {
        // 1. Lấy PDF bytes trực tiếp từ service
        val pdfBytes = paymentService.printDiscount(discountId)

        // 2. Trả về ResponseEntity
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=discount.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @GetMapping("advance/{feeAdvanceId}")
    fun printFeeAdvance(@PathVariable feeAdvanceId: UUID): ResponseEntity<ByteArray> {
        val pdfBytes = paymentService.printFeeAdvance(feeAdvanceId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=advance.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

}