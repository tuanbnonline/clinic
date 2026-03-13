package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.util.*

interface PromotionServiceProjection {

    fun getId(): UUID?
    fun getProgramId(): UUID?
    fun getServiceGroupId(): UUID?
    fun getServiceId(): UUID?
    fun getDiscountRate(): Double?
    fun getDiscountValue(): BigDecimal?

    fun getServiceGroupName(): String?
    fun getServiceName(): String?

}
