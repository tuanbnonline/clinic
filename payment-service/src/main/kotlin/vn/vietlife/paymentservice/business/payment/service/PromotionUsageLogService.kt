package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader
import vn.vietlife.paymentservice.business.payment.entity.PromotionUsageLog
import vn.vietlife.paymentservice.business.payment.repository.PromotionUsageLogRepository
import java.time.LocalDateTime
import java.util.*

@Service("paymentPromotionUsageLogService") // P3: tranh trung ten bean giua cac module his-core
class PromotionUsageLogService(
    private val promotionUsageLogRepository: PromotionUsageLogRepository,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun deletePromotionUsageLogByRegisterIdAndPromotionIdId(registerId: UUID, promotionId: UUID): PromotionUsageLog? {
        return promotionUsageLogRepository.findFirstByPromotionId(promotionId)?.apply {
            isDeleted = true
            promotionUsageLogRepository.save(this)
        }
    }

    fun createPromotionUsageLogWhenPayment(
        discountItem: HmsFeeDiscount, fee: Fee, invoiceHeader: InvoiceHeader?, serialVoucher: String?,
        serialMemberShip: String?
    ): PromotionUsageLog {
        try {
            val promotionUsageLog = PromotionUsageLog().apply {
                promotionId = discountItem.discountRef!!
                customerId = discountItem.patientId
                refId = discountItem.registerId
                invoiceId = invoiceHeader?.id
                invoiceValue = invoiceHeader?.grandTotal
                discount = fee.feeDiscount
                date = LocalDateTime.now()
                voucherSerial = serialVoucher
                membershipSerial = serialMemberShip
            }
            return promotionUsageLogRepository.save(promotionUsageLog)
        } catch (e: Exception) {
            logger.error("Error inserting Promotion Usage Log after payment", e)
            throw e
        }
    }
}