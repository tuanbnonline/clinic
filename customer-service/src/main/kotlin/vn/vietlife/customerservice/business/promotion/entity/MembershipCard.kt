package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime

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
    var status: MembershipCardStatus? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var version: Int? = 0,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,

    @Transient
    var memcardSerial: List<MembershipSerial>? = null,
) : BaseEntity(), Cloneable {
    public override fun clone(): MembershipCard {
        return MembershipCard(
            this.id,
            this.type,
            this.code,
            this.name,
            this.minRevenue,
            this.minVisit,
            this.discountPercent,
            this.duration,
            this.note,
            this.status,
            this.isActive,
            this.isDeleted,
            this.version,
        )
    }
}

enum class MembershipCardStatus {
    NEW,
    USED,
    CANCELED,
}
