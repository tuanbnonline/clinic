package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime

interface PromotionProgramProjection {
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdateBy(): String?
    fun getId(): Long?
    fun getTypeId(): Long?
    fun getCode(): String?
    fun getName(): String?
    fun getSiteId(): Long?
    fun getEffectiveDate(): LocalDateTime?
    fun getExpireDate(): LocalDateTime?
    fun getMaxUsage(): Long?
    fun getOnlyVoucher(): Boolean?
    fun getOnlyMembershipcard(): Boolean?
    fun getEmployeeId(): Long?
    fun getBudget(): BigDecimal?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getSiteName(): String?
    fun getTypeName(): String?
}