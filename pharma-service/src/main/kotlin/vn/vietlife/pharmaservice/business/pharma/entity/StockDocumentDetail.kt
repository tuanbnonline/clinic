package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StockDocumentDetailStatusEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.pharma.StockDocumentDetailStatus
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentDetailProjection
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
    var docReceiptDate: LocalDate? = null,
    var presDetailId: UUID? = null,
    //Số lượng bán trước khi bệnh nhân không lấy thuốc
    var preQuantity: Double? = null,

    //Số lượng được duyệt
    var approvedQuantity: Double? = null,

    var reasonDiscountRef: UUID? = null,
    var discountTier: Int? = null,

) : BaseEntity(), Cloneable {
    fun toStockDocumentPatient(
        psdDetailId: UUID? = null,
        scope: Scope? = null,
        reasonDiscount: UUID? = null,

        morningDosageFrequencyId: UUID? = null,
        morningQtyPerDosage: Double? = null,
        noonDosageFrequencyId: UUID? = null,
        noonQtyPerDosage: Double? = null,
        eveningDosageFrequencyId: UUID? = null,
        eveningQtyPerDosage: Double? = null,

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
            morningDosageFrequencyId = morningDosageFrequencyId,
            morningQtyPerDosage = morningQtyPerDosage,
            noonDosageFrequencyId = noonDosageFrequencyId,
            noonQtyPerDosage = noonQtyPerDosage,
            eveningDosageFrequencyId = eveningDosageFrequencyId,
            eveningQtyPerDosage = eveningQtyPerDosage,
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

    constructor(projection: StockDocumentDetailProjection) : this(
        id = projection.getId(),
        psdId = projection.getPsdId(),
        pharmaId = projection.getPharmaId(),
        batchNumber = projection.getBatchNumber(),
        registerNumber = projection.getRegisterNumber(),
        importNumber = projection.getImportNumber(),
        unitId = projection.getUnitId(),
        requestQuantity = projection.getRequestQuantity(),
        quantity = projection.getQuantity(),
        discountRate = projection.getDiscountRate(),
        discountValue = projection.getDiscountValue(),
        pricePurchase = projection.getPricePurchase(),
        priceCost = projection.getPriceCost(),
        priceSell = projection.getPriceSell(),
        priceTypeId = projection.getPriceTypeId(),
        vatRate = projection.getVatRate(),
        vatValue = projection.getVatValue(),
        otherTaxRate = projection.getOtherTaxRate(),
        otherTaxValue = projection.getOtherTaxValue(),
        totalPurchaseValue = projection.getTotalPurchaseValue(),
        totalCostValue = projection.getTotalCostValue(),
        status = projection.getStatus(),
        pharmaResourceId = projection.getPharmaResourceId(),
        docRef = projection.getDocRef(),
        expireDate = projection.getExpireDate(),
        description = projection.getDescription(),
        isActive = projection.getIsActive(),
        isDeleted = projection.getIsDeleted(),
        totalPayment = projection.getTotalPayment(),
        stockAmount = projection.getStockAmount(),
        reason = projection.getReason(),
        docReceiptId = projection.getDocReceiptId(),
        presDetailId = projection.getPresDetailId(),
    ) {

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
    public override fun clone(): StockDocumentDetail {
        return StockDocumentDetail(
            id = this.id,
            psdId = this.psdId,
            pharmaId = this.pharmaId,
            batchNumber = this.batchNumber,
            registerNumber = this.registerNumber,
            importNumber = this.importNumber,
            unitId = this.unitId,
            requestQuantity = this.requestQuantity,
            quantity = this.quantity,
            discountRate = this.discountRate,
            discountValue = this.discountValue,
            pricePurchase = this.pricePurchase,
            priceCost = this.priceCost,
            priceSell = this.priceSell,
            priceTypeId = this.priceTypeId,
            vatRate = this.vatRate,
            vatValue = this.vatValue,
            otherTaxRate = this.otherTaxRate,
            otherTaxValue = this.otherTaxValue,
            totalPurchaseValue = this.totalPurchaseValue,
            totalCostValue = this.totalCostValue,
            status = this.status,
            pharmaResourceId = this.pharmaResourceId,
            docRef = this.docRef,
            expireDate = this.expireDate,
            description = this.description,
            isActive = this.isActive,
            isDeleted = this.isDeleted,
            totalPayment = this.totalPayment,
            stockAmount = this.stockAmount,
            reason = this.reason,
            docReceiptId = this.docReceiptId,
            docReceiptDate = this.docReceiptDate,
            presDetailId = this.presDetailId,
            preQuantity = this.preQuantity,
            approvedQuantity = this.approvedQuantity,
        )
    }
}

