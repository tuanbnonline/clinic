package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "membership_card_member")
class MembershipCardMember(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var membershipCardSerialId: UUID? = null,
    var membershipCardSerial: String? = null,
    var membershipCardId: UUID? = null,
    var membershipCardPublishId: UUID? = null,
    var customerId: UUID? = null,
    var isMainCustomer: Boolean? = false,
    var relationId: UUID? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()
