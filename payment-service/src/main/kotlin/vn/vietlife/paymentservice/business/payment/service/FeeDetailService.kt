package vn.vietlife.paymentservice.business.payment.service

import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository
import vn.vietlife.api.internal.OutpatientInternalApi
import java.util.*

@Service
class FeeDetailService(
    private val feeDetailRepository: FeeDetailRepository,
    private val outpatientClient: OutpatientInternalApi, // P2: port noi bo - cung transaction
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun getLstFeeDetailByFeeId(feeId: UUID, status: RegisterServiceStatus?): List<FeeDetailResponse> {
        return feeDetailRepository.findAllByFeeId(feeId, status)
    }

    fun getLstFeeDetailByFeeIdsIn(lstFeeId: List<UUID>, status: RegisterServiceStatus?, pageable: Pageable): List<FeeDetailResponse> {
        return feeDetailRepository.findAllByStatusAndFeeIdsIn(lstFeeId, status, pageable)
    }

    fun updateIsCancel(lstFeeDetailId: List<UUID>?): List<HmsFeeDetail> {
        try {

            val lstFeeDetail = feeDetailRepository.findAllByIdIn(lstFeeDetailId!!)
            val lstIdRegisterServiceCancel = lstFeeDetail.map { it.feeItemId }
            val updatedEntities = lstFeeDetail.map { feeDetail ->
                feeDetail.apply {
                    isCancel = true
                }
            }
            feeDetailRepository.saveAll(updatedEntities)

            //update trạng thai dvu sau khi huy phieu thu
            outpatientClient.updateStatusRegisterServiceWhenCancelPayment(lstIdRegisterServiceCancel)
            return updatedEntities
        } catch (e: Exception) {
            logger.error("Error updating fee_detail after cancel payment: ${e.message}", e)
            throw e
        }
    }
}