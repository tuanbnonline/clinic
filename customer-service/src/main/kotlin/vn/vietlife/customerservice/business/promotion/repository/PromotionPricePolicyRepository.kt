package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.customerservice.business.promotion.entity.PromotionPricePolicy

interface PromotionPricePolicyRepository : JpaRepository<PromotionPricePolicy, Long> {
}