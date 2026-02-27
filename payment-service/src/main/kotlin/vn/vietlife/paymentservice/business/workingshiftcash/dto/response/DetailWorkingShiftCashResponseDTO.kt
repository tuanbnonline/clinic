package vn.vietlife.paymentservice.business.workingshiftcash.dto.response

import vn.vietlife.core.constant.payment.WorkingShiftCashStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class DetailWorkingShiftCashResponseDTO(

    var id: UUID? = null,
    var shiftCode: String? = null,
    var openedAt: LocalDateTime? = null, //Thời gian mở ca
    var closedAt: LocalDateTime? = null, //Thời gian đóng ca
    var closedBy: String? = null, //Người đóng ca
    var openedBy: String? = null, //Người mở ca
    var handedOverBy: UUID? = null, //Người bàn giao
    var openingCash: BigDecimal? = null, //Tiền quỹ đầu ca
    var expectedCash: BigDecimal? = null, //Tiền sổ sách cuối ca
    var actualCash: BigDecimal? = null, //Tiền thực tế cuối ca
    var officialCash: BigDecimal? = null, //Tiền chốt
    var withdrawnCash: BigDecimal? = null, //Tiền rút ra
    var remainingCash: BigDecimal? = null, //Tiền còn lại chốt ca
    var difference: BigDecimal? = null, //Tiền chênh lệch
    var status: WorkingShiftCashStatus? = null, //Fix enum: Đang mở/ Đã đóng
)