package vn.vietlife.paymentservice.business.workingshiftcash.dto.request

import vn.vietlife.core.constant.payment.WorkingShiftCashStatus
import java.math.BigDecimal
import java.util.UUID

data class CloseWorkingShiftCashRequest(

    var id: UUID? = null,

    var actualCash: BigDecimal? = null,

    var officialCash: BigDecimal? = null,

    var withdrawnCash: BigDecimal? = null,

    var remainingCash: BigDecimal? = null, // officialCash - withdrawnCash

    var closingNote : String? = null,

    var status: WorkingShiftCashStatus? = null,

)