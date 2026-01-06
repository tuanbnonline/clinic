package vn.vietlife.paymentservice.business.merchant.sse.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import vn.vietlife.paymentservice.business.merchant.sse.publish.PaymentEventPublisher

@RestController
@RequestMapping("/api/v1/payments")
class PaymentSseController(
    private val publisher: PaymentEventPublisher
) {

    @GetMapping("/{txId}/subscribe")
    fun subscribe(@PathVariable txId: String): SseEmitter {
        return publisher.subscribe(txId)
    }
}
