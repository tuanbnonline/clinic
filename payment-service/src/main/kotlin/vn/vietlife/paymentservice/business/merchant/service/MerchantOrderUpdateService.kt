package vn.vietlife.paymentservice.business.merchant.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.payment.PaymentTransactionMethodType
import vn.vietlife.core.constant.payment.PaymentTransactionType
import vn.vietlife.paymentservice.business.merchant.exception.PaymentTransactionException
import vn.vietlife.paymentservice.business.payment.dto.response.MerchantOrderUpdateResponse
import vn.vietlife.paymentservice.business.payment.service.PaymentTransactionMethodService
import vn.vietlife.paymentservice.business.payment.service.PaymentTransactionService
import vn.vietlife.paymentservice.integration.mb.dto.request.MBBankMerchantOrderUpdateRequest
import vn.vietlife.utils.feign.common.PharmaClient

@Service
class MerchantOrderUpdateService(
    private val paymentTransactionService: PaymentTransactionService,
    private val pharmaClient: PharmaClient,
    private val objectMapper: ObjectMapper,
    private val paymentTransactionMethodService: PaymentTransactionMethodService,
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

        return when (type) {
            PaymentTransactionType.SERVICE -> handleServiceUpdateOrder(request)
            PaymentTransactionType.PHARMA -> handlePharmaUpdateOrder(request)
        }
    }


    fun handlePharmaUpdateOrder(request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {
        //Update feePharma
        val paymentTransaction =
            paymentTransactionService.getPaymentTransactionByCode(request.referenceLabelCode!!).apply {
            }

        try {
            val methods = paymentTransactionMethodService.getByPaymentTransactionIdAndMethodType(
                paymentTransaction.id!!,
                PaymentTransactionMethodType.QR
            )
            val qrMethod = methods.first()
            paymentTransactionMethodService.completeMethodById(qrMethod.id!!)

//            val request = objectMapper.treeToValue(data, PayPresFeignRequest::class.java)
//            pharmaClient.payPres(
//                request.apply {
//                    psdIds = listOf(psdId!!)
//                }
//            )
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

    fun handleServiceUpdateOrder(request: MBBankMerchantOrderUpdateRequest): MerchantOrderUpdateResponse {

        val paymentTransaction =
            paymentTransactionService.getPaymentTransactionByCode(request.referenceLabelCode!!).apply {
            }

        try {
            val methods = paymentTransactionMethodService.getByPaymentTransactionIdAndMethodType(
                paymentTransaction.id!!,
                PaymentTransactionMethodType.QR
            )
            val qrMethod = methods.first()
            paymentTransactionMethodService.completeMethodById(qrMethod.id!!)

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
}