package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.util.*

interface PromotionPharmaProjection {

    fun getId(): UUID?
    fun getProgramId(): UUID?
    fun getPharmaGroupId(): UUID?
    fun getPharmaId(): UUID?
    fun getDiscountRate(): Double?
    fun getDiscountValue(): BigDecimal?

    fun getPharmaGroupName(): String?
    fun getPharmaName(): String?

}
