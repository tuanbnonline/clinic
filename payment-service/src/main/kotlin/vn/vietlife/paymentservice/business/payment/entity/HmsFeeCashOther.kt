package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.FeeCashOtherTypeEnumType
import vn.vietlife.core.constant.payment.FeeCashOtherType
import vn.vietlife.utils.abac.ResourceDef
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "FEE_CASH_OTHER", name = "Phiếu thu khác")
@Entity
@Table(schema = "hms", name = "fee_cash_other")
class HmsFeeCashOther(
    var code: String? = null,
    @Type(FeeCashOtherTypeEnumType::class)
    @Column(columnDefinition = "hms.fee_cash_other_type")
    var type: FeeCashOtherType? = null,
    var reasonId: UUID? = null,
    var total: BigDecimal? = null,
    var payerId: UUID? = null,
    var payerName: String? = null,
    var employee: UUID? = null,
    var date: LocalDate? = null,
    var feeMethod: UUID? = null,
    var note: String? = null,
) : HmsFee()

