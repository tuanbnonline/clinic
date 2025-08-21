package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface MembershipCardProjection {
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdatedBy(): String?
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getMinRevenue(): BigDecimal?
    fun getMinVisit(): Int?
    fun getDiscountPercent(): Double?
    fun getDuration(): Int?
    fun getNote(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getType(): UUID?
    fun getTypeName(): String?
}