package vn.vietlife.paymentservice.business.workingshiftcash.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class DetailCloseWorkingShiftCashResponseDTO(

    var id: UUID? = null,
    var shiftCode: String? = null,
    var openedAt: LocalDateTime? = null, //Thời gian mở ca
    var closedBy: String? = null, //Người đóng ca
    var expectedCash: BigDecimal? = null, //Tiền sổ sách cuối ca
)