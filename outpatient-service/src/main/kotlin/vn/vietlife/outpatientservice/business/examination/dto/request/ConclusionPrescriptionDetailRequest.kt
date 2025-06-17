package vn.vietlife.outpatientservice.business.examination.dto.request

data class ConclusionPrescriptionDetailRequest(
    var priceType: Long? = null,
    var itemId: Long? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: Long? = null,
    var unitSell: Long? = null,
    var duringDay: Int? = null,
    var totalQty: Int? = null,
    var routeId: Long? = null,
    var guideUseText: String? = null,
    var note: String? = null,
)
