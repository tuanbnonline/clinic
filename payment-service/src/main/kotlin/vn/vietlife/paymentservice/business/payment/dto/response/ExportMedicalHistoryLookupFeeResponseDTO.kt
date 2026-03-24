package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class ExportMedicalHistoryLookupFeeResponseDTO(
    var index: Int? = 0,

    var serviceId: UUID? = null, // id của registerService
    var serviceName: String? = null,
    var priceType: String? = null,

    var combo: Boolean? = null,

    var price: BigDecimal? = null,
    var additionalFee: BigDecimal? = null,
    var quantity: Long? = null,
    var intoMoney: BigDecimal? = null,
    var intoMoneyString: String? = null,
    var discount: BigDecimal? = null,
    var costAfter: BigDecimal? = null,

    var status: RegisterServiceStatus? = null,
    var feeStatus: FeeStatus? = null,
    var feeStatusString: String? = null,

    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var registerCode: String? = null,
    var registerType: UUID? = null,

    var feeAdvance: BigDecimal? = null,
    var comboId: UUID? = null,

    var sId: UUID? = null,

    var typePriceId: UUID? = null,

    var feeIsCancel: Boolean? = null,
    var feeNumber: String? = null,
    var cancelNo: String? = null,

    var insuranceAmount: BigDecimal? = null,

    var feeDate: LocalDate? = null,
    var feeDateString: String? = null,

    var feeId: String? = null,

    var payBefore: Boolean? = null
)