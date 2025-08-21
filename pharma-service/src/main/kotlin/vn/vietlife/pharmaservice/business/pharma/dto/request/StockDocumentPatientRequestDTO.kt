package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.Scope
import java.math.BigDecimal
import java.util.*

data class StockDocumentPatientRequestDTO(
    //Luu vao document detail
    var psdId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Int? = null,
    var quantity: Int? = null,
    var purchasePrice: BigDecimal? = null,
    var costPrice: BigDecimal? = null,
    var priceTypeId: UUID? = null,
    var priceSell: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var status: String? = null,
    var pharmaResourceId: UUID? = null,
    var docRef: UUID? = null,

    //Luu vao document patient
    var scope: Scope? = null,
    var psdDetailId: UUID? = null,
    var pricePurchase: BigDecimal? = null,
    var priceBase: BigDecimal? = null,
    var priceSub: BigDecimal? = null,
    var totalCost: BigDecimal? = null,
    var totalSub: BigDecimal? = null,
    var totalPayment: BigDecimal? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Double? = null,
    var unitUse: UUID? = null,
    var reasonDiscount: UUID? = null,
    var duringDay: Long? = null,
    var totalQty: Double? = null,
    var routeId: UUID? = null,
    var guideUserText: String? = null,
    var note: String? = null,
    var patientId: UUID? = null,
    var medicalRecordId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var prescriptionId: UUID? = null,
    var doctorId: UUID? = null,
    var deptId: UUID? = null,
    var paymentStatus: UUID? = null,
    var amountPaid: BigDecimal? = null,
    var statusDocument: StockDocumentStatus? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    //For booking

    val storageId: UUID? = null,

    ) {
}