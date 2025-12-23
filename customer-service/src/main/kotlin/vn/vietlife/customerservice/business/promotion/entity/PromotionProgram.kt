package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.sercurity.resource.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "PROMOTION", name = "Chương trình khuyến mại")
@Entity
@Table(schema = "hms", name = "promotion_program")
@ErrorCode("PP")
class PromotionProgram(
    @Id
    @GeneratedValue
    var id: UUID? = null,
    var typeId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var siteId: UUID? = null,
    var effectiveDate: LocalDateTime? = null,
    var expireDate: LocalDateTime? = null,
    var maxUsage: Long? = null,
    var onlyVoucher: Boolean? = null,
    var onlyMembershipcard: Boolean? = null,
    var employeeId: UUID? = null,
    var budget: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()