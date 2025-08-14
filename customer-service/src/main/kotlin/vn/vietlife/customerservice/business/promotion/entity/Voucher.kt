package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Transient
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(name = "voucher")
@ErrorCode("VOU")
class Voucher(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var type: UUID? = null,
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