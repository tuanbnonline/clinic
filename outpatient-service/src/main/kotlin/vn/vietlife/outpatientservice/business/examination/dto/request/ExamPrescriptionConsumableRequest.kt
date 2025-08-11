package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.core.constant.ExamPrescriptionStatus
import java.time.LocalDate

data class ExamPrescriptionConsumableRequest(
    val storageId: Long? = null,
    val status: ExamPrescriptionStatus? = ExamPrescriptionStatus.RELEASED,

    val priceType: Long? = null,
    val itemId: Long? = null,
    val unitUse: Long? = null,
    val totalQty: Long? = null,
    val guideUseText: String? = null,
    val note: String? = null,

    val batchNumber: String? = null,
    val expireDate: LocalDate? = null,
    val price: Double? = null,
    val totalAmount: Double? = null,
    val isFree: Boolean? = null,

    val storageStockQuantityId: Long? = null,
)
