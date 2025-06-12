package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "promotion_program")
@ErrorCode("PP")
class PromotionProgram(
    @Id
    @GeneratedValue
    var id: Long? = null,
    var typeId: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var siteId: Long? = null,
    var effectiveDate: LocalDateTime? = null,
    var expireDate: LocalDateTime? = null,
    var maxUsage: Long? = null,
    var onlyVoucher: Boolean? = null,
    var onlyMembershipcard: Boolean? = null,
    var employeeId: Long? = null,
    var budget: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()