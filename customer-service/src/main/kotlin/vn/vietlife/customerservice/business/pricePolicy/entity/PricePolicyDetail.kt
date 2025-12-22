package vn.vietlife.customerservice.business.pricePolicy.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "price_policy_detail")
class PricePolicyDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var pricePolicyId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var value: Double? = null,
)