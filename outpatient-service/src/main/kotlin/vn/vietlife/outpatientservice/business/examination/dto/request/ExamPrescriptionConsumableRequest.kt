package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.core.constant.ExamPrescriptionStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ExamPrescriptionConsumableRequest(
    val storageId: UUID? = null,
    val status: ExamPrescriptionStatus? = ExamPrescriptionStatus.RELEASED,

    val priceType: UUID? = null,
    val itemId: UUID? = null,
    val unitUse: UUID? = null,
    val totalQty: Long? = null,
    val guideUseText: String? = null,
    val note: String? = null,

    val batchNumber: String? = null,
    val expireDate: LocalDate? = null,
    val price: BigDecimal? = null,
    val totalAmount: BigDecimal? = null,
    val isFree: Boolean? = null,

    val storageStockQuantityId: UUID? = null,
    val docRef: UUID? = null,
)
