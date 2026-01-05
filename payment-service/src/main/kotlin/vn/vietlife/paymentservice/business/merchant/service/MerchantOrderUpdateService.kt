package vn.vietlife.paymentservice.business.merchant.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.merchant.sse.payload.PaymentStatusEvent
import vn.vietlife.paymentservice.business.merchant.sse.publish.PaymentEventPublisher
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.integration.mb.dto.request.MBBankMerchantOrderUpdateRequest

@Service
class MerchantOrderUpdateService(
    private val paymentEventPublisher: PaymentEventPublisher
) {
    private val logger = LoggerFactory.getLogger(MerchantOrderUpdateService::class.java)
    fun updateOrder(request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {
        logger.info("[UPDATE_ORDER_REQUEST]: $request")
        //QR type 1 chú ý billNumber

        //QR type 2 chú ý consumerLabelTerm

        //QR type 4 chú ý referenceLabelCode
        paymentEventPublisher.publish(PaymentStatusEvent())
        return MerchantOrderUpdateResponse(
            resCode = "00",
            resDesc = "Giao dịch thành công"
        )

    }
}