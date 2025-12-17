package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "membership_publish")
class MembershipPublish(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var version: Long? = null,
    var membershipId: UUID? = null,
    var quantity: Long? = null,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var issuedEmp: Long? = null,
)