package vn.vietlife.customerservice.business.pricePolicy.entity

import jakarta.persistence.*

@Entity
@Table(name = "price_policy_detail")
class PricePolicyDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var pricePolicyId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var value: Double? = null,
)