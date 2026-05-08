package vn.vietlife.utils.feign.dto.request.outpatient

import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ExamPrescriptionFeignRequest(
    var id: UUID? = null,
    var examId: UUID? = null,
    var code: String? = null,
    var doctorId: UUID? = null,
    var type: ExamPrescriptionType? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var prescriptionDate: LocalDateTime? = null,
    var items: List<ExamPrescriptionItem> = emptyList(),
)

data class ExamPrescriptionItem(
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
    var price: BigDecimal? = null,
    var totalAmount: BigDecimal? = null,
    var isFree: Boolean? = null,

    var docRef: UUID? = null,
) {
}
data class ExamPrescriptionFeignResponse(
    var id: UUID? = null,
    var examId: UUID? = null,
    var code: String? = null,
    var doctorId: UUID? = null,
    var type: ExamPrescriptionType? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var prescriptionDate: LocalDateTime? = null,
)
