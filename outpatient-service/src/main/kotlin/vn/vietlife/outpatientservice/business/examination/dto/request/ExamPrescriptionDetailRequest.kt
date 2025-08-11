package vn.vietlife.outpatientservice.business.examination.dto.request

import java.time.LocalDate

data class ExamPrescriptionDetailRequest(
    var priceType: Long? = null,
    var itemId: Long? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: Long? = null,
    var unitSell: Long? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: Long? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: Double? = null,
    var totalAmount: Double? = null,
    var isFree: Boolean? = null,
)
