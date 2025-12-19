package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DiscountReasonCodeEnum
import vn.vietlife.core.constant.payment.DiscountReasonCode
import vn.vietlife.sercurity.resource.ResourceDef
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "FEE_DISCOUNT", name = "Phiếu giảm giá")
@Entity
@Table(schema = "hms", name = "fee_discount")
class HmsFeeDiscount(

    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var payId: UUID? = null,
    var discountNo: String? = null,
    var discountType: Int? = null,
    var discountMethod: Int? = null,
    var discountReason: UUID? = null,
    var discountRef: UUID? = null,
    var discountRefNo: String? = null,
    var discountTotal: BigDecimal? = null,
    var description: String? = null,
    var employeeId: UUID? = null,
    var feeDiscountTime: LocalDateTime? = null,
    @Type(DiscountReasonCodeEnum::class)
    @Column(columnDefinition = "hms.discount_reason_code")
    var discountReasonCode: DiscountReasonCode? = null,
    ) : HmsFee()