package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import java.time.LocalDate

data class ExamPrescriptionConsumableRequest(
    var pharmaType: Long? = null,
    var storageId: Long? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.RELEASED,

    var priceType: Long? = null,
    var itemId: Long? = null,
    var unitUse: Long? = null,
    var totalQty: Int? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: Double? = null,
    var totalAmount: Double? = null,
    var isFree: Boolean? = null,
)
