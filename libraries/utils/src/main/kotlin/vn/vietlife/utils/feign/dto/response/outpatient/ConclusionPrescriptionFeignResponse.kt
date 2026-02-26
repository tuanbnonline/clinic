package vn.vietlife.utils.feign.dto.response.outpatient

import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.utils.feign.dto.response.ExamResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.util.ArrayList
import java.util.Date
import java.util.UUID

data class ConclusionPrescriptionFeignResponse(
    var id: UUID? = null,
    var code: String? = null,
    var pharmaType: UUID? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var details: List<ConclusionPrescriptionDetailFeignResponse>? = ArrayList(),
    var exam: ExamResponse? = null,
)

data class ConclusionPrescriptionDetailFeignResponse(

    var id: UUID? = null,
    var prescriptionId: UUID? = null,
    var priceType: UUID? = null,
    var priceTypeName: String? = null,
    var itemId: UUID? = null,
    var itemCode: String? = null,
    var itemName: String? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var unitUseName: String? = null,
    var unitSell: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var pharmaClass: UUID? = null,
    var pharmaClassName: String? = null,

    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Int? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Int? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Int? = null,

    var batchNumber: String? = null,
    var expireDate: Date? = null,
    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
)
