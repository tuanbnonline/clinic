package vn.vietlife.outpatientservice.business.examination.dto.request

import java.time.LocalDate
import java.util.*

data class ExamPrescriptionDetailRequest(
    var priceType: UUID? = null,
    var itemId: UUID? = null,
    var frequencyQuantity: Int? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var unitSell: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: Double? = null,
    var totalAmount: Double? = null,
    var isFree: Boolean? = null,
)
