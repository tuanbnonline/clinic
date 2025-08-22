package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeDiscountDetailRepository
import java.util.*

@Service
class FeeDiscountDetailService(
    private val feeDiscountDetailRepository: FeeDiscountDetailRepository,
) {
    fun getAllByDiscountId(discountId: UUID): List<HmsFeeDiscountDetail> {
        return feeDiscountDetailRepository.findAllByDiscountId(discountId)
    }
}