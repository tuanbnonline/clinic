package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "membership_history")
class MembershipHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var membershipCardId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var date: LocalDate? = null,
    var paymentId: UUID? = null,
    var total: BigDecimal? = null,
    var payment: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var point: Int? = null,
    var level: Int? = null,
) : BaseEntity() {
}