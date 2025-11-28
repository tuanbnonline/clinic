package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancelDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelDetailRepository
import java.util.*

@Service
class FeeCancelDetailService(
    private val feeCancelDetailRepository: FeeCancelDetailRepository
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun getLstFeeCancelDetail(
        patientId: UUID,
        registerId: UUID?,
        serviceComboCustomerId: UUID?
    ): List<HmsFeeCancelDetail> {
        return feeCancelDetailRepository.getLstFeeCancelDetail(patientId, registerId, serviceComboCustomerId)
    }

    fun delete(id: UUID): HmsFeeCancelDetail? {
        return try {
            val feeCancelDetail = feeCancelDetailRepository.findById(id).orElse(null) ?: return null
            feeCancelDetail.apply {
                isDeleted = true
            }.let { feeCancelDetailRepository.save(it) }
        } catch (e: Exception) {
            logger.error("Lỗi khi xóa phiếu hủy: ${e.message}", e)
            throw e
        }

    }
}