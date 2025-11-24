package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository
import java.util.*

@Service
class FeeDetailService(
    private val feeDetailRepository: FeeDetailRepository,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun getLstFeeDetailByFeeId(feeId: UUID, status: RegisterServiceStatus?): List<FeeDetailResponse> {
        return feeDetailRepository.findAllByFeeId(feeId, status)
    }

    fun updateIsCancel(lstFeeDetailId: List<UUID>?): List<HmsFeeDetail> {
        try {

            val lstFeeDetail = feeDetailRepository.findAllById(lstFeeDetailId!!)
            val updatedEntities = lstFeeDetail.map { feeDetail ->
                feeDetail.apply {
                    isCancel = true
                }
            }
            return feeDetailRepository.saveAll(updatedEntities)
        } catch (e: Exception) {
            logger.error("Error updating fee_detail after cancel payment: ${e.message}", e)
            throw e
        }
    }
}