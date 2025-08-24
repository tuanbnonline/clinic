package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.VoucherHistory
import vn.vietlife.paymentservice.business.payment.repository.VoucherHistoryRepository
import java.time.LocalDate

@Service
class VoucherHistoryService(
    private val voucherHistoryRepository: VoucherHistoryRepository,
) {
    val logger = LoggerFactory.getLogger(this::class.java)
    fun insertVoucherHistory(
        discountItem: HmsFeeDiscount, fee: Fee
    ): VoucherHistory {
        try {
            val voucherHistory = VoucherHistory().apply {
                voucherId = discountItem.discountRef
                serial = discountItem.discountRefNo
                patientId = discountItem.patientId
                registerId = discountItem.registerId
                paymentId = fee.id
                total = fee.feePaymentTotal
                payment = fee.feePayment
                discount = fee.feeDiscount
                date = LocalDate.now()
            }
            return voucherHistoryRepository.save(voucherHistory)
        } catch (e: Exception) {
            logger.error("Error inserting voucher history after payment", e)
            throw e
        }
    }
}