package vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres

import org.jetbrains.annotations.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.common.StorageStockBase
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockPresResponse(
    var general: PrescriptionGeneralResponse = PrescriptionGeneralResponse(),
    var details: MutableList<PrescriptionItemResponse> = mutableListOf(),

    )

data class PrescriptionGeneralResponse(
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

data class PrescriptionItemResponse(
    var pharmaId: UUID,
    val pharmaName: String? = null,

    var requestQuantity: Double? = null,
    var unitId: UUID? = null,
    val unitName: String? = null,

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
    val batchDetails: List<PrescriptionItemBatchResponse> = emptyList(),
)

data class PrescriptionItemBatchResponse(
    var id: UUID? = null,
    override var storageId: UUID?,
    override var expireDate: LocalDate?,
    override var docRef: UUID?,
    override var docDate: LocalDate?,
    override var priceCost: BigDecimal?,
    override var pricePurchase: BigDecimal?,
    override var pharmaId: UUID?,
    override var unitId: UUID?,
    override var quantity: Double?,
    override var batchNumber: String?,
    override var priceSell: BigDecimal?,
) : StorageStockBase