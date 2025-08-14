package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Transient
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(name = "membership_card")
class MembershipCard(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var type: UUID? = null,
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
        )
    }
}

enum class MembershipCardStatus {
    NEW,
    USED,
    CANCELED,
}
