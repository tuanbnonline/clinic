package vn.vietlife.paymentservice.business.workingshiftcash.dto.request

import java.math.BigDecimal
import java.util.UUID

data class OpenWorkingShiftCashRequest(

    var workingShiftId: UUID? = null,

    var openingCash: BigDecimal? = null,

    var handedOverBy: UUID? = null,

    var openedBy: UUID? = null,

    var openingNote: String? = null,

)