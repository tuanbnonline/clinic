package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentDetailStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "pharma_stock_document_detail")
class StockDocumentDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var psdId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Long? = null,
    var quantity: Double? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var priceTypeId: UUID? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var totalPurchaseValue: BigDecimal? = null,
    var totalCostValue: BigDecimal? = null,
    var status: StockDocumentDetailStatus? = null,
    var pharmaResourceId: UUID? = null,
    var docRef: UUID? = null,
    var expireDate: LocalDate? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var totalPayment: BigDecimal? = null,
    var stockAmount: Double? = null,
    var reason: UUID? = null,
    var docReceiptId: UUID? = null,
) : BaseEntity() {
    fun toStockDocumentPatient(
        psdDetailId: Long? = null,
        scope: Scope? = null,
        reasonDiscount: Long? = null,
        dosageFrequencyId: Long? = null,
        qtyPerDosage: Double? = null,
        unitUse: Long? = null,
        duringDay: Long? = null,
        totalQty: Double? = null,
        routeId: Long? = null,
        guideUserText: String? = null,
        note: String? = null,
        patientId: Long? = null,
        medicalRecordId: Long? = null,
        registerId: Long? = null,
        examId: Long? = null,
        prescriptionId: Long? = null,
        doctorId: Long? = null,
        deptId: Long? = null,
        paymentStatus: Long? = null,
        amountPaid: BigDecimal? = null,
        statusDocument: StockDocumentStatus? = null,
    ): StockDocumentPatient {
        return StockDocumentPatient(
            id = this.id,
            scope = scope,
            psdDetailId = psdDetailId,
            pharmaId = this.pharmaId,
            batchNumber = this.batchNumber,
            registerNumber = this.registerNumber,
            importNumber = this.importNumber,
            unitId = this.unitId,
            requestQuantity = this.requestQuantity,
            quantity = this.quantity,
            priceTypeId = this.priceTypeId,
            priceSell = this.priceSell,
            pricePurchase = this.pricePurchase,
            vatRate = this.vatRate,
            vatValue = this.vatValue,
            discountRate = this.discountRate,
            discountValue = this.discountValue,
            reasonDiscount = reasonDiscount,
            totalPayment = this.totalPayment,
            dosageFrequencyId = dosageFrequencyId,
            qtyPerDosage = qtyPerDosage,
            unitUse = unitUse,
            duringDay = duringDay,
            totalQty = totalQty,
            routeId = routeId,
            guideUserText = guideUserText,
            note = note,
            patientId = patientId,
            medicalRecordId = medicalRecordId,
            registerId = registerId,
            examId = examId,
            prescriptionId = prescriptionId,
            doctorId = doctorId,
            deptId = deptId,
            paymentStatus = paymentStatus,
            amountPaid = amountPaid,
            statusDocument = statusDocument,
            description = this.description,
        )
    }
}

