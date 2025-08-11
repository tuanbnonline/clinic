package vn.vietlife.outpatientservice.business.register.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class RegisterPoliciesRegisterResponse(
    val registerId: Long,
    var vouchers: MutableList<VoucherRegisterPolicyProjection> = mutableListOf(),
    var memberships: MutableList<MembershipRegisterPolicyProjection> = mutableListOf(),
    var promotions: MutableList<PromotionRegisterPolicyProjection> = mutableListOf(),
    var pricePolicies: MutableList<PricePolicyRegisterPolicyProjection> = mutableListOf(),
)

interface VoucherRegisterPolicyProjection {
    fun getId(): Long?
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
    fun getId(): Long?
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

interface PricePolicyRegisterPolicyProjection {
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
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
}
