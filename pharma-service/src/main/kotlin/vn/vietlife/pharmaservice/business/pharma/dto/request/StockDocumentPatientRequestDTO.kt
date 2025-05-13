package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.pharmaservice.business.pharma.constant.Scope
import vn.vietlife.pharmaservice.business.pharma.constant.StockDocumentStatus
import java.math.BigDecimal

data class StockDocumentPatientRequestDTO(
    //Luu vao document detail
    var psdId: Long? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: Long? = null,
    var requestQuantity: Int? = null,
    var quantity: Int? = null,
    var purchasePrice: BigDecimal? = null,
    var costPrice: BigDecimal? = null,
    var priceTypeId: Long? = null,
    var priceSell: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var status: String? = null,
    var pharmaResourceId: Long? = null,
    var docRef: Long? = null,

    //Luu vao document patient
    var scope: Scope? = null,
    var psdDetailId: Long? = null,
    var pricePurchase: BigDecimal? = null,
    var priceBase: BigDecimal? = null,
    var priceSub: BigDecimal? = null,
    var totalCost: BigDecimal? = null,
    var totalSub: BigDecimal? = null,
    var totalPayment: BigDecimal? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Double? = null,
    var unitUse: Long? = null,
    var reasonDiscount: Long? = null,
    var duringDay: Long? = null,
    var totalQty: Double? = null,
    var routeId: Long? = null,
    var guideUserText: String? = null,
    var note: String? = null,
    var patientId: Long? = null,
    var medicalRecordId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var prescriptionId: Long? = null,
    var doctorId: Long? = null,
    var deptId: Long? = null,
    var paymentStatus: Long? = null,
    var amountPaid: BigDecimal? = null,
    var statusDocument: StockDocumentStatus? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    //For booking

    val storageId: Long? = null,

) {
}