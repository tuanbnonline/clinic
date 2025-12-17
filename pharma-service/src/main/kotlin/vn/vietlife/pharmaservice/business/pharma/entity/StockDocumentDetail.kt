package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StockDocumentDetailStatusEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.pharma.StockDocumentDetailStatus
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "pharma_stock_document_detail")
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
    var requestQuantity: Double? = null,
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
    @Type(StockDocumentDetailStatusEnumType::class)
    @Column(columnDefinition = "hms.stock_document_detail_status")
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
    var presDetailId: UUID? = null,
) : BaseEntity() {
    fun toStockDocumentPatient(
        psdDetailId: UUID? = null,
        scope: Scope? = null,
        reasonDiscount: UUID? = null,
        dosageFrequencyId: UUID? = null,
        qtyPerDosage: Double? = null,
        unitUse: UUID? = null,
        duringDay: Long? = null,
        totalQty: Double? = null,
        routeId: UUID? = null,
        guideUserText: String? = null,
        note: String? = null,
        patientId: UUID? = null,
        medicalRecordId: UUID? = null,
        registerId: UUID? = null,
        examId: UUID? = null,
        prescriptionId: UUID? = null,
        doctorId: UUID? = null,
        deptId: UUID? = null,
        paymentStatus: UUID? = null,
        amountPaid: BigDecimal? = null,
        statusDocument: StockDocumentStatus? = null,
    ): StockDocumentPatient {
        return StockDocumentPatient(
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


//    fun fromExamPrescriptionDetailRequest(request: ExamPrescriptionDetailRequest): StockDocumentDetail {
//        return StockDocumentDetail(
//            pharmaId = request.itemId,
//            batchNumber = request.batchNumber,
//            registerNumber = request.registerNumber,
//            importNumber = request.importNumber,
//            unitId = request.unitId,
//            requestQuantity = request.requestQuantity,
//            quantity = request.quantity,
//            discountRate = request.discountRate,
//            discountValue = request.discountValue,
//            pricePurchase = request.pricePurchase,
//            priceCost = request.priceCost,
//            priceSell = request.priceSell,
//            priceTypeId = request.priceTypeId,
//            vatRate = request.vatRate,
//            vatValue = request.vatValue,
//            otherTaxRate = request.otherTaxRate,
//            otherTaxValue = request.otherTaxValue,
//            totalPurchaseValue = request.totalPurchaseValue,
//            totalCostValue = request.totalCostValue,
//            status = request.status,
//            pharmaResourceId = request.pharmaResourceId,
//            docRef = request.docRef,
//            expireDate = request.expireDate,
//            description = request.description,
//            isActive = request.isActive,
//            isDeleted = request.isDeleted,
//            totalPayment = request.totalPayment,
//            stockAmount = request.stockAmount,
//            reason = request.reason,
//            docReceiptId = request.docReceiptId,
//        )
//    }
}

