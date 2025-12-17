package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "membership_card_services")
class MembershipCardServices(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var membershipId: UUID? = null,
    var serviceId: UUID? = null,
)