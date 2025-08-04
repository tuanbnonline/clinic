package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate

@Entity
@Table(name = "membership_serial")
@ErrorCode(errorCode = "MSE")
class MembershipSerial(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var membershipId: Long? = null,
    var membershipPublishId: Long? = null,
    var serial: String? = null,
    var customerId: Long? = null,
    var issueDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var status: MembershipSerialStatus? = null,
    var isDeleted: Boolean? = false,
) : BaseEntity()

enum class MembershipSerialStatus {
    NEW,
    ISSUED,
    EXPIRED,
    CANCELED
}