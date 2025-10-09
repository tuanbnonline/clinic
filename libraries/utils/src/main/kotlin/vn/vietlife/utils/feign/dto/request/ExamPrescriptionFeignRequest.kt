package vn.vietlife.utils.feign.dto.request

import vn.vietlife.core.constant.ExamPrescriptionStatus
import java.time.LocalDate
import java.util.*

data class ExamPrescriptionFeignRequest(
    var examId: UUID? = null,
    var prescriptionId: UUID? = null,
    var conclusion: ConclusionFeignRequest? = null,
)

data class ConclusionFeignRequest(

    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.PENDING,
    var detail: List<ExamPrescriptionDetailRequest>? = ArrayList(),
)

data class ExamPrescriptionDetailRequest(
    var priceType: UUID? = null,
    var itemId: UUID? = null,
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
