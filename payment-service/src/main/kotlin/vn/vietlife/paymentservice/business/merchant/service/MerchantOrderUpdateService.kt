package vn.vietlife.paymentservice.business.merchant.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionException
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.integration.mb.dto.request.MBBankMerchantOrderUpdateRequest

@Service
class MerchantOrderUpdateService(
    private val paymentTransactionService: PaymentTransactionService
) {
    private val logger = LoggerFactory.getLogger(MerchantOrderUpdateService::class.java)
    fun updateOrder(request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {
        logger.info("[UPDATE_ORDER_REQUEST]: $request")
        //QR type 1 chú ý billNumber

        //QR type 2 chú ý consumerLabelTerm

        //QR type 4 chú ý referenceLabelCode
        val type = when {
            request.referenceLabelCode?.startsWith(PaymentTransactionType.SERVICE.prefix) == true -> PaymentTransactionType.SERVICE
            request.referenceLabelCode?.startsWith(PaymentTransactionType.PHARMA.prefix) == true -> PaymentTransactionType.PHARMA
            else -> {
                throw PaymentTransactionException("cannotDetermineType", "Không xác định được loại thanh toán")
            }
        }

        val paymentTransaction =
            paymentTransactionService.getPaymentTransactionByCode(request.referenceLabelCode).apply {
                status = PaymentTransactionStatus.SUCCESS
                paymentTransactionService.savePaymentTransaction(this)
            }

        return when (type) {
            PaymentTransactionType.SERVICE -> handleServiceUpdateOrder(paymentTransaction)
            PaymentTransactionType.PHARMA -> handlePharmaUpdateOrder(paymentTransaction)
        }
    }


    fun handlePharmaUpdateOrder(pharmaTransaction: PaymentTransaction): MerchantOrderUpdateResponse {
        //Update feePharma
        val feePharmaId = pharmaTransaction.refId

        return MerchantOrderUpdateResponse(
            resCode = "00",
            resDesc = "Giao dịch thành công"
        )
    }

    fun handleServiceUpdateOrder(pharmaTransaction: PaymentTransaction): MerchantOrderUpdateResponse {
        return MerchantOrderUpdateResponse(
            resCode = "00",
            resDesc = "Giao dịch thành công"
        )
    }
}