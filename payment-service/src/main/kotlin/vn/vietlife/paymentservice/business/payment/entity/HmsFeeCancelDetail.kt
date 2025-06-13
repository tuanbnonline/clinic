package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "hms_fee_cancel_detail")
class HmsFeeCancelDetail(

    var cancelId: Long? = null,
    var cancelNo: String? = null,
    var cancelItem: Long? = null,
    var cancel: BigDecimal? = null,
) : HmsFee() {
}