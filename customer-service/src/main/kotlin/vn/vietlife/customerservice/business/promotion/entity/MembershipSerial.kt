package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "membership_serial")
class MembershipSerial(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var cardTypeId: Long? = null,
    var serial: String? = null,
    var customerId: Long? = null,
    var issueDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var status: MembershipStatus? = null,
    var isDeleted: Boolean? = false,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,
) : BaseEntity()

enum class MembershipStatus {
    NEW,
    ISSUED,
    EXPIRED,
}