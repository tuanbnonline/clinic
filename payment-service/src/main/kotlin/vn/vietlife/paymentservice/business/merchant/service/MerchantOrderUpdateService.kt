package vn.vietlife.paymentservice.business.merchant.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionStatus
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionException
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.business.payment.entity.PaymentTransaction
import vn.vietlife.paymentservice.business.payment.service.PaymentTransactionService
import vn.vietlife.paymentservice.integration.mb.dto.request.MBBankMerchantOrderUpdateRequest
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.pharma.PayPresFeignRequest

@Service
class MerchantOrderUpdateService(
    private val paymentTransactionService: PaymentTransactionService,
    private val pharmaClient: PharmaClient,
    private val objectMapper: ObjectMapper,
) {
    private val logger = LoggerFactory.getLogger(MerchantOrderUpdateService::class.java)

    @Transactional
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
        val psdId = pharmaTransaction.stockDocumentId
        val data = pharmaTransaction.data
        try {
            val request = objectMapper.treeToValue(data, PayPresFeignRequest::class.java)
            pharmaClient.payPres(
                request.apply {
                    psdIds = listOf(psdId!!)
                }
            )
        } catch (e: Exception) {
            return MerchantOrderUpdateResponse(
                resCode = "99",
                resDesc = "Internal error"
            )
        }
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