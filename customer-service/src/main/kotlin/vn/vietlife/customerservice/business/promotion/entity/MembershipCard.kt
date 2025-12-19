package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.MembershipCardStatusEnumType
import vn.vietlife.core.constant.customer.MembershipCardStatus
import vn.vietlife.sercurity.resource.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@ResourceDef(code = "MEMBERSHIP_CARD", name = "Danh mục thẻ khách hàng")
@Entity
@Table(schema = "hms", name = "membership_card")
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
    @Type(MembershipCardStatusEnumType::class)
    @Column(columnDefinition = "hms.membership_card_status")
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


