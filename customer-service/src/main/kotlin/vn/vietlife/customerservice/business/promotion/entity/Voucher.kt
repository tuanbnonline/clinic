package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.VoucherStatusEnumType
import vn.vietlife.core.constant.customer.VoucherStatus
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
    @Type(VoucherStatusEnumType::class)
    @Column(columnDefinition = "hms.voucher_status")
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
