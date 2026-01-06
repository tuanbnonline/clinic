package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface PromotionProgramProjection {
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdateBy(): String?
    fun getId(): UUID?
    fun getTypeId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getSiteId(): UUID?
    fun getEffectiveDate(): LocalDateTime?
    fun getExpireDate(): LocalDateTime?
    fun getMaxUsage(): Long?
    fun getOnlyVoucher(): Boolean?
    fun getOnlyMembershipcard(): Boolean?
    fun getEmployeeId(): UUID?
    fun getBudget(): BigDecimal?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getSiteName(): String?
    fun getTypeName(): String?
    fun getHasCloseMember(): Boolean?
}