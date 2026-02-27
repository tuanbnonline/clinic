package vn.vietlife.paymentservice.business.workingshiftcash.dto.response

import vn.vietlife.core.constant.payment.WorkingShiftCashStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class SearchWorkingShiftCashResponseDTO(

    var id: UUID? = null,

    var status: WorkingShiftCashStatus? = null,

    var shiftCode: String? = null,

    var openedAt: LocalDateTime? = null,

    var openedBy: String? = null,

    var closedAt: LocalDateTime? = null,

    var closedBy: String? = null,

    var openingCash: BigDecimal? = null,

    var expectedCash: BigDecimal? = null,

    var withdrawnCash: BigDecimal? = null,

    var remainingCash: BigDecimal? = null
)