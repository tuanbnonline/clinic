package vn.vietlife.customerservice.business.promotion.dto.projection

interface PromotionRegisterTypeProjection {
    fun getId(): Long?
    fun getRegisterTypeName(): String?
    fun getPriceTypeName(): String?
    fun getRegisterTypeId(): Long?
    fun getPriceTypeId(): Long?

}