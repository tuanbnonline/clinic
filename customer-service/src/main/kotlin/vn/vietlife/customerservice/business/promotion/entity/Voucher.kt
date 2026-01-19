package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.VoucherDiscountTypeEnumType
import vn.vietlife.core.config.enum.VoucherStatusEnumType
import vn.vietlife.core.constant.customer.VoucherDiscountType
import vn.vietlife.core.constant.customer.VoucherStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.util.*

@ResourceDef(code = "VOUCHER", name = "Danh mục voucher")
@Entity
@Table(schema = "hms", name = "voucher")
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
    var discountAmount: BigDecimal? = null,
    @Transient
    var voucherSerials: List<VoucherSerial>? = null,
    @Type(VoucherDiscountTypeEnumType::class)
    @Column(columnDefinition = "hms.voucher_discount_type")
    var discountType: VoucherDiscountType? = VoucherDiscountType.PERCENT,
) : BaseEntity() {
}
