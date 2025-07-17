package vn.vietlife.customerservice.business.pricePolicy.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface PricePolicyProjection {
    fun getId(): Long?
    fun getSiteId(): Long?
    fun getSiteName(): String?
    fun getCode(): String?
    fun getName(): String?
    fun getEffectiveDate(): LocalDate?
    fun getExpireDate(): LocalDate?
    fun getDocumentNumber(): String?
    fun getRegisterTypeId(): Long?
    fun getRegisterTypeName(): String?
    fun getPriceTypeId(): Long?
    fun getPriceTypeName(): String?
    fun getScope(): Short?
    fun getMaxLimitOutpatient(): BigDecimal?
    fun getMaxLimitInpatient(): BigDecimal?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

}