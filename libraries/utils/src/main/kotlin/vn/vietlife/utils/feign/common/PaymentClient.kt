package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.feign.dto.request.FeeDiscountRequest
import vn.vietlife.utils.feign.dto.request.payment.DeleteByRegisterPolicy
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import vn.vietlife.utils.feign.dto.request.payment.feepharma.FeePharmaInvoicerHeaderRequest
import vn.vietlife.utils.feign.dto.response.payment.PaymentTransactionFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

// P2: payment-service hợp nhất vào his-core; contextId giữ bean tách biệt
@FeignClient(name = "his-core", contextId = "paymentClient")
interface PaymentClient {
    @DeleteMapping("/api/v1/fee-discount/delete-by-register-policy")
    fun deleteByDiscountRefIdNotAndRegisterId(@RequestBody request: DeleteByRegisterPolicy): FeignResponse<Any>

    @PostMapping("/api/v1/invoice-header/save-from-fee-pharma")
    fun saveInvoiceHeader(@RequestBody request: FeePharmaInvoicerHeaderRequest): FeignResponse<List<InvoiceLogPublishResponse>>

    @GetMapping("/api/v1/payment-transaction/get-by-stock-id")
    fun getPaymentTransactionByStockId(@RequestParam stockId: UUID): FeignResponse<PaymentTransactionFeignResponse>

    @PostMapping("/api/v1/fee-discount/save-fee-discounts")
    fun saveFeeDiscounts(@RequestBody request: List<FeeDiscountRequest>): FeignResponse<Void>

    @PostMapping("/api/v1/invoice-log/{invoiceHeaderId}")
    fun createOrUpdateInvoiceLog(
        @PathVariable invoiceHeaderId: UUID,
        @RequestBody invoiceLogPublishes: List<InvoiceLogPublishResponse>,
    ): FeignResponse<Unit>
}