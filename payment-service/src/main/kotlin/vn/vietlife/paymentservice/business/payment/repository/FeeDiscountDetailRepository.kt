package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import java.util.*

@Repository
interface FeeDiscountDetailRepository : JpaRepository<HmsFeeDiscountDetail, UUID> {

    fun findAllByDiscountId(discountId: UUID): List<HmsFeeDiscountDetail>
}