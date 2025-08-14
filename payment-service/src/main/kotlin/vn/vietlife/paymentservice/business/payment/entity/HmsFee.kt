package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@MappedSuperclass
abstract class HmsFee(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    open var siteId: UUID? = null,
    open var isActive: Boolean = true,
    open var isDeleted: Boolean = false,
) : BaseEntity() {
}