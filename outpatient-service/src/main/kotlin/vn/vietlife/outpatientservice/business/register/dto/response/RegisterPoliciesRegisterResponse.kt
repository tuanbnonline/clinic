package vn.vietlife.outpatientservice.business.register.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class RegisterPoliciesRegisterResponse(
    val registerId: UUID,
    var vouchers: MutableList<VoucherRegisterPolicyProjection> = mutableListOf(),
    var memberships: MutableList<MembershipRegisterPolicyProjection> = mutableListOf(),
    var promotions: MutableList<PromotionRegisterPolicyProjection> = mutableListOf(),
    var pricePolicies: MutableList<PricePolicyRegisterPolicyProjection> = mutableListOf(),
)

interface VoucherRegisterPolicyProjection {
    fun getId(): UUID?
    fun getType(): Long?
    fun getTypeName(): String?
    fun getCode(): String?
    fun getName(): String?
    fun getStatus(): Short?
    fun getSerial(): String?
    fun getDiscountPercent(): Double?
    fun getValidFrom(): LocalDate?
    fun getValidTo(): LocalDate?
    fun getUsed(): Boolean?
}

interface MembershipRegisterPolicyProjection {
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
    fun getType(): Long?
    fun getTypeName(): String?
}

interface PromotionRegisterPolicyProjection {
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
}

interface PricePolicyRegisterPolicyProjection {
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
    fun getScope(): Short?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}
