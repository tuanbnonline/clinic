package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import vn.vietlife.utils.audit.BaseEntity

@MappedSuperclass
abstract class HmsFee(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    open var siteId: Long? = null,
    open var isActive: Boolean = true,
    open var isDeleted: Boolean = false,
) : BaseEntity() {
}