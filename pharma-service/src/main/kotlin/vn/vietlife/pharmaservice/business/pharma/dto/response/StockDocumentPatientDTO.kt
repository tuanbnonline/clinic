package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.Scope
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient}
 */
data class StockDocumentPatientDTO(
    var id: UUID? = null,
    var scope: Scope? = null,
    var psdDetailId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Long? = null,
    var quantity: Double? = null,
    var priceTypeId: UUID? = null,
    var pricePurchase: BigDecimal? = null,
    var priceBase: BigDecimal? = null,
    var priceSub: BigDecimal? = null,
    var totalCost: BigDecimal? = null,
    var totalSub: BigDecimal? = null,
    var totalPayment: BigDecimal? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Double? = null,
    var unitUse: UUID? = null,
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
    var isDeleted: Boolean? = false
) : Serializable {
    constructor(c: StockDocumentPatient) : this(
        id = c.id,
        scope = c.scope,
        psdDetailId = c.psdDetailId,
        pharmaId = c.pharmaId,
        batchNumber = c.batchNumber,
        registerNumber = c.registerNumber,
        importNumber = c.importNumber,
        unitId = c.unitId,
        requestQuantity = c.requestQuantity,
        quantity = c.quantity,
        priceTypeId = c.priceTypeId,
        pricePurchase = c.pricePurchase,
        priceBase = c.priceBase,
        priceSub = c.priceSub,
        totalCost = c.totalCost,
        totalSub = c.totalSub,
        totalPayment = c.totalPayment,
        dosageFrequencyId = c.dosageFrequencyId,
        qtyPerDosage = c.qtyPerDosage,
        unitUse = c.unitUse,
        duringDay = c.duringDay,
        totalQty = c.totalQty,
        routeId = c.routeId,
        guideUserText = c.guideUserText,
        note = c.note,
        patientId = c.patientId,
        medicalRecordId = c.medicalRecordId,
        registerId = c.registerId,
        examId = c.examId,
        prescriptionId = c.prescriptionId,
        doctorId = c.doctorId,
        deptId = c.deptId,
        paymentStatus = c.paymentStatus,
        amountPaid = c.amountPaid,
        statusDocument = c.statusDocument,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
    )
}