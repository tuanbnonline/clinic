package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode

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
    var valid: Long? = null,
    var status: VoucherStatus? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var discountPercent: Double? = null,
    @Transient
    var voucherSerials: List<VoucherSerial>? = null,
) : BaseEntity(), Cloneable {
    public override fun clone(): Voucher {
        return Voucher(
            id = this.id,
            type = this.type,
            code = this.code,
            name = this.name,
            isDeleted = this.isDeleted,
            discountPercent = this.discountPercent,
        )
    }
}

enum class VoucherStatus {
    NEW,
    USED,
    EXPIRED,
    CANCELED,
}