package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*

@Entity
@Table(name = "membership_card_services")
class MembershipCardServices(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var membershipId: Long? = null,
    var serviceId: Long? = null,
) {
}