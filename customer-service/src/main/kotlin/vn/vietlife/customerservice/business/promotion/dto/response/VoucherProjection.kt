package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.VoucherStatus
import java.time.LocalDateTime

interface VoucherProjection {
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdatedBy(): String?
    fun getId(): Long?
    fun getType(): Long?
    fun getTypeName(): String?
    fun getCode(): String?
    fun getName(): String?
    fun getQuantity(): Int?
    fun getValidFrom(): LocalDateTime?
    fun getValidTo(): LocalDateTime?
    fun getUsageLimit(): Long?
    fun getStatus(): VoucherStatus?
}