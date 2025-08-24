package vn.vietlife.customerservice.business.promotion.dto.projection

import java.util.*

interface PromotionRegisterTypeProjection {
    fun getId(): UUID?
    fun getRegisterTypeName(): String?
    fun getPriceTypeName(): String?
    fun getRegisterTypeId(): UUID?
    fun getPriceTypeId(): UUID?

}