package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import vn.vietlife.core.constant.payment.DiscountReasonCode
import java.util.*

data class PresDiscountPharmaRequest(
    var pharmaId: UUID,
    var reasonDiscountCode: DiscountReasonCode,
    var reasonDiscountRef: UUID? = null,
    var pharmaGroupId: UUID? = null,
)
