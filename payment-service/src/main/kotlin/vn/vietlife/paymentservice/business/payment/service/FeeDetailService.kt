package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.repository.FeeDetailRepository

@Service
class FeeDetailService(
    private val feeDetailRepository: FeeDetailRepository,
) {
    fun getLstFeeDetailByFeeId(feeId: Long): List<FeeDetailResponse> {
        return feeDetailRepository.findByFeeId(feeId)
    }
}