package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.PromotionUsageLog
import vn.vietlife.paymentservice.business.payment.repository.PromotionUsageLogRepository
import vn.vietlife.utils.feign.common.CustomerClient
import java.time.LocalDateTime
import java.util.*

@Service
class PromotionUsageLogService(
    private val promotionUsageLogRepository: PromotionUsageLogRepository,
    private val customerClient: CustomerClient,
) {

    val logger = LoggerFactory.getLogger(this::class.java)

    fun deletePromotionUsageLogByRegisterIdAndPromotionIdId(registerId: UUID, promotionId: UUID): PromotionUsageLog? {
        return promotionUsageLogRepository.findFirstByPromotionId(promotionId)?.apply {
            isDeleted = true
            promotionUsageLogRepository.save(this)
        }
    }

    fun createPromotionUsageLogWhenPayment(discountItem: HmsFeeDiscount, fee: Fee): PromotionUsageLog {
        try {
            val voucherSerialId = customerClient.getVoucherSerialByPromotionIdAndSerial(discountItem.discountRef, discountItem.discountRefNo)
            val membershipSerialId = customerClient.getMembershipSerialByPromotionIdAndSerial(discountItem.discountRef, discountItem.discountRefNo)
            val promotionUsageLog = PromotionUsageLog().apply {
                promotionId = discountItem.discountRef!!
                customerId = discountItem.patientId
                refId = discountItem.registerId
                invoiceId = null //trong TH k xuất hóa đơn, có xuất hóa đơn thì insert thêm
                invoiceValue = null
                discount = fee.feeDiscount
                date = LocalDateTime.now()
                voucherSerial = null
                membershipSerial = null
            }
            return promotionUsageLogRepository.save(promotionUsageLog)
        } catch (e: Exception) {
            logger.error("Error inserting Promotion Usage Log after payment", e)
            throw e
        }
    }
}