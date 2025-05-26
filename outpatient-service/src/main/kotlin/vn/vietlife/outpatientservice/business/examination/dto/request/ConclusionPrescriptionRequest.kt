package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus

data class ConclusionPrescriptionRequest(
    var pharmaType: Long? = null,
    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.PENDING,
    var detail: List<ConclusionPrescriptionDetailRequest>? = ArrayList(),
) {
}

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

