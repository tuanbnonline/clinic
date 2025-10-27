package vn.vietlife.customerservice.business.pricePolicy.dto.response

import vn.vietlife.core.constant.Scope
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface PricePolicyProjection {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getSiteName(): String?
    fun getCode(): String?
    fun getName(): String?
    fun getEffectiveDate(): LocalDate?
    fun getExpireDate(): LocalDate?
    fun getDocumentNumber(): String?
    fun getRegisterTypeId(): UUID?
    fun getRegisterTypeName(): String?
    fun getPriceTypeId(): UUID?
    fun getPriceTypeName(): String?
    fun getScope(): Scope?
    fun getMaxLimitOutpatient(): BigDecimal?
    fun getMaxLimitInpatient(): BigDecimal?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

}