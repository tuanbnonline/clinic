package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import org.jetbrains.annotations.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockPresRequest(
    val general: PrescriptionGeneralRequest,
    val details: List<PrescriptionItemRequest>,

    )

data class PrescriptionGeneralRequest(
    val psdId: UUID? = null,
    var code: String? = null,
    var num: String? = null,
    var storageOutId: UUID? = null,
    var currencyId: UUID? = null,

    var pharmaResourceId: UUID? = null,
    var patientId: UUID? = null,

    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: UUID? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    var status: StockDocumentStatus? = null,
    var pharmaRequisition: Long? = null,
)

data class PrescriptionItemRequest(
    var pharmaId: UUID,
    var requestQuantity: Double? = null,
    var unitId: UUID? = null,
    @field:NotNull
    var quantity: Double,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var reasonDiscount: UUID? = null,
    var routeId: UUID? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Double? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var note: String? = null,
    var guideUserText: String? = null,
)
