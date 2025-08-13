package vn.vietlife.utils.feign.dto.request

import vn.vietlife.core.constant.ExamPrescriptionStatus
import java.time.LocalDate

data class ExamPrescriptionFeignRequest(
    var examId: Long? = null,
    var prescriptionId: Long? = null,
    var conclusion: Any? = null,
)

data class ConclusionFeignRequest(

    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.PENDING,
    var detail: List<ExamPrescriptionDetailRequest>? = ArrayList(),
)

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
