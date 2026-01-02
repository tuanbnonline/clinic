package vn.vietlife.customerservice.business.promotion.dto.projection

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface PromotionProgramProjection {
    var id: UUID?
    var typeId: UUID?
    var code: String?
    var name: String?
    var siteId: UUID?
    var effectiveDate: LocalDateTime?
    var expireDate: LocalDateTime?
    var maxUsage: Long?
    var onlyVoucher: Boolean?
    var onlyMembershipcard: Boolean?
    var employeeId: UUID?
    var budget: BigDecimal?
    var description: String?
    var isActive: Boolean?
    var isDeleted: Boolean?
    var hasCloseMember: Boolean?
}