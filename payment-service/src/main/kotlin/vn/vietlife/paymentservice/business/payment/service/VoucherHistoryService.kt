package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.Fee
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscount
import vn.vietlife.paymentservice.business.payment.entity.VoucherHistory
import vn.vietlife.paymentservice.business.payment.repository.VoucherHistoryRepository
import vn.vietlife.utils.feign.common.CustomerClient
import java.time.LocalDate
import java.util.*

@Service("paymentVoucherHistoryService") // P3: tranh trung ten bean giua cac module his-core
class VoucherHistoryService(
    private val voucherHistoryRepository: VoucherHistoryRepository,
    private val customerClient: CustomerClient,
) {
    val logger = LoggerFactory.getLogger(this::class.java)
    fun insertVoucherHistory(
        discountItem: HmsFeeDiscount, fee: Fee,
    ): VoucherHistory {
        try {
//            val voucherSerial = discountItem.discountRef?.let { customerClient.getVoucherSerialById(it) }
            val voucherHistory = VoucherHistory().apply {
//                voucherId = discountItem.discountRef
                voucherSerialId = discountItem.discountRef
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

    fun deleteVoucherHistoryByVoucherSerialIdAndRegisterId(registerId: UUID, serialId: UUID): VoucherHistory? {
        return voucherHistoryRepository.findFirstByRegisterIdAndVoucherSerialId(registerId, serialId)?.apply {
            isDeleted = true
            voucherHistoryRepository.save(this)
        }
    }
}