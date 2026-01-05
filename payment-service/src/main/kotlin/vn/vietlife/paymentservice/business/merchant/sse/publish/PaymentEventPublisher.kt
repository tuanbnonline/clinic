package vn.vietlife.paymentservice.business.merchant.sse.publish

import org.springframework.stereotype.Component
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import vn.vietlife.paymentservice.business.merchant.sse.payload.PaymentStatusEvent
import java.util.concurrent.ConcurrentHashMap

@Component
class PaymentEventPublisher {

    private val emitters = ConcurrentHashMap<String, SseEmitter>()

    fun subscribe(txId: String): SseEmitter {
        val emitter = SseEmitter(5 * 60 * 1000)
        emitters[txId] = emitter

        emitter.onCompletion { emitters.remove(txId) }
        emitter.onTimeout { emitters.remove(txId) }

        return emitter
    }

    fun publish(event: PaymentStatusEvent) {
        emitters[event.transactionId]?.let {
            try {
                it.send(
                    SseEmitter.event()
                        .name("payment-status")
                        .data(event)
                )
                it.complete()
            } catch (ex: Exception) {
                emitters.remove(event.transactionId)
            }
        }
    }
}
