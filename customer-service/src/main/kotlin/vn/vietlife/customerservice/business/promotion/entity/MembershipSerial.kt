package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "membership_serial")
@ErrorCode(errorCode = "MSE")
class MembershipSerial(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var membershipId: UUID? = null,
    var membershipPublishId: UUID? = null,
    var serial: String? = null,
    var customerId: UUID? = null,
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