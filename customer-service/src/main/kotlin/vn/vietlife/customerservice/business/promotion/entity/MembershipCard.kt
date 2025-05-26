package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal

@Entity
@Table(name = "membership_card")
class MembershipCard(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var type: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var minRevenue: BigDecimal? = null,
    var minVisit: Int? = null,
    var discountPercent: Double? = null,
    var duration: Int? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()