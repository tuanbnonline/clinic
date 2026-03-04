package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.payment.FeeTypeExpense
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ExportFeeExpenseResponseDTO(
    var index: Int? = 0,

    var id: UUID? = null,
    var code: String? = null,
    var receivedName: String? = null,
    var note: String? = null,

    var total: BigDecimal? = null,
    var totalString: String? = null,

    var reasonId: UUID? = null,
    var reasonName: String? = null,

    var type: FeeTypeExpense? = null,
    var typeString: String? = null,

    var employee: String? = null,

    var date: LocalDate? = null,
    var dateString: String? = null
)