package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.repository.PromotionPricePolicyRepository

@Service
class PromotionPricePolicyService(
    private val promotionPricePolicyRepository: PromotionPricePolicyRepository
) {

}