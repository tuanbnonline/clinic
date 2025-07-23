package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "membership_publish")
class MembershipPublish(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var version: Long? = null,
    var membershipId: Long? = null,
    var quantity: Long? = null,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var issuedEmp: Long? = null,
) {
}