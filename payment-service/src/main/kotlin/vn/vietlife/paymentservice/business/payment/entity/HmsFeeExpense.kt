package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.FeeTypeExpenseEnumType
import vn.vietlife.core.constant.payment.FeeTypeExpense
import vn.vietlife.sercurity.resource.ResourceDef
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "FEE_EXPENSE", name = "Phiếu chi")
@Entity
@Table(schema = "hms", name = "fee_expense")
class HmsFeeExpense(
    var code: String? = null,
    @Type(FeeTypeExpenseEnumType::class)
    @Column(columnDefinition = "hms.fee_type_expense")
    var type: FeeTypeExpense? = null,
    var reasonId: UUID? = null,
    var total: BigDecimal? = null,
    var receivedId: UUID? = null,
    var receivedName: String? = null,
    var employee: UUID? = null,
    var date: LocalDate? = null,
    var note: String? = null,
) : HmsFee()


