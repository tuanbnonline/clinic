package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_cancel_detail")
class HmsFeeCancelDetail(

    var cancelId: UUID? = null,
    var cancelNo: String? = null,
    var cancelItem: UUID? = null,
    var cancel: BigDecimal? = null,
) : HmsFee()