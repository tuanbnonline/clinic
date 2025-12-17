package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.MembershipSerialStatusEnumType
import vn.vietlife.core.constant.customer.MembershipSerialStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "membership_serial")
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
    @Type(MembershipSerialStatusEnumType::class)
    @Column(columnDefinition = "hms.membership_serial_status")
    var status: MembershipSerialStatus? = null,
    var isDeleted: Boolean? = false,
) : BaseEntity()

