package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDateTime

@Entity
@Table(name = "voucher")
@ErrorCode("VOU")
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
    var status: VoucherStatus? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var version: Int? = 0,
    var discountPercent: Double? = null,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,
    var note: String? = null,
    @Transient
    var voucherSerial: List<VoucherSerial>? = null,
) : BaseEntity(), Cloneable {
    public override fun clone(): Voucher {
        return Voucher(
            this.id,
            this.type,
            this.code,
            this.name,
            this.quantity,
            this.validFrom,
            this.validTo,
            this.usageLimit,
            this.status,
            this.isActive,
            this.isDeleted,
            this.version,
            this.discountPercent,
        )
    }
}

enum class VoucherStatus {
    NEW,
    USED,
    EXPIRED,
    CANCELED,
}