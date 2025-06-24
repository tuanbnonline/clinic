package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal

interface PromotionServiceProjection {

    fun getId(): Long?
    fun getProgramId(): Long?
    fun getServiceGroupId(): Long?
    fun getServiceId(): Long?
    fun getDiscountRate(): Double?
    fun getDiscountValue(): BigDecimal?

    fun getServiceGroupName(): String?
    fun getServiceName(): String?

}
