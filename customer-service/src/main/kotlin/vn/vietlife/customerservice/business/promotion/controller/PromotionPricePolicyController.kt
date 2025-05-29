package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.service.PromotionPricePolicyService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/promotion-price-policies")
class PromotionPricePolicyController(
    private val promotionPricePolicyService: PromotionPricePolicyService
) {

}