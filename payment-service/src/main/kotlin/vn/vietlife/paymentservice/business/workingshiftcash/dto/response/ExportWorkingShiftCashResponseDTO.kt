package vn.vietlife.paymentservice.business.workingshiftcash.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class ExportWorkingShiftCashResponseDTO(

    var index: Int? = 0,

    var id: UUID? = null,

    var status: String? = null,

    var shiftCode: String? = null,

    var openedAt: LocalDateTime? = null,

    var openedBy: String? = null,

    var closedAt: LocalDateTime? = null,

    var closedBy: String? = null,

    var openingCash: BigDecimal? = null,

    var expectedCash: BigDecimal? = null,

    var withdrawnCash: BigDecimal? = null,

    var remainingCash: BigDecimal? = null,

    var openedAtString: String? = null,

    var closedAtString: String? = null,

    var openingCashString: String? = null,

    var expectedCashString: String? = null,

    var withdrawnCashString: String? = null,

    var remainingCashString: String? = null,
)