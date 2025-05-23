package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

@Entity
@Table(name = "voucher")
class Voucher(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var type: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var quantity: Int? = null,
    var validFrom: LocalDateTime? = null,
    var validTo: LocalDateTime? = null,
    var usageLimit: Long? = null,
    var used: Int? = null,
    var status: VoucherStatus? = null,
    var isActive: Long? = null,
    var isDeleted: Long? = null,
) : BaseEntity()

enum class VoucherStatus {
    NEW,
    USED,
    EXPIRED,
    CANCELED,
}