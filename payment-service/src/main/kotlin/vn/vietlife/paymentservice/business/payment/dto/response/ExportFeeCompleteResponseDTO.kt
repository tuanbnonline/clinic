package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.payment.FeeType
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ExportFeeCompleteResponseDTO(
    var index: Int? = 0,

    var feeId: UUID? = null,
    var registerId: UUID? = null,
    var serviceComboCustomerId: UUID? = null,

    var feeNumber: String? = null,
    var registerCode: String? = null,
    var customerName: String? = null,

    var yearOfBirth: Long? = null,
    var dateOfBirth: LocalDate? = null,
    var dateOfBirthString: String? = null,

    var gender: String? = null,

    var feePaymentTotal: BigDecimal? = null,
    var feePaymentTotalString: String? = null,

    var feeDate: LocalDate? = null,
    var feeDateString: String? = null,

    var feeType: FeeType? = null,
    var feeTypeString: String? = null,

    var feeStatus: String? = null,
    var feeEmp: String? = null,

    var vat: Boolean? = null
)