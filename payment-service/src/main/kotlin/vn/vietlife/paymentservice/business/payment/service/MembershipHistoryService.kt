package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.MembershipHistory
import vn.vietlife.paymentservice.business.payment.repository.MembershipHistoryRepository
import java.time.LocalDate
import java.util.*

@Service("paymentMembershipHistoryService") // P3: tranh trung ten bean giua cac module his-core
class MembershipHistoryService(
    private val repo: MembershipHistoryRepository,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun insertMembershipHistory(
        discountItem: HmsFeeDiscount, fee: Fee,
    ): MembershipHistory {
        try {
//            val memberShipCard =
            val membershipHistory = MembershipHistory().apply {
//                membershipCardId = discountItem.discountRef
                membershipCardSerialId = discountItem.discountRef
                serial = discountItem.discountRefNo
                patientId = discountItem.patientId
                registerId = discountItem.registerId
                paymentId = fee.id
                total = fee.feePaymentTotal
                payment = fee.feePayment
                discount = fee.feeDiscount
                point = null
                level = null
                date = LocalDate.now()
            }
            return repo.save(membershipHistory)
        } catch (e: Exception) {
            logger.error("Error inserting membership_history after payment", e)
            throw e
        }

    }

    fun deleteMembershipHistoryByRegisterIdAndSerialId(registerId: UUID, serialId: UUID): MembershipHistory? {
        return repo.findFirstByRegisterIdAndMembershipCardSerialId(registerId, serialId)?.apply {
            isDeleted = true
            repo.save(this)
        }
    }
}