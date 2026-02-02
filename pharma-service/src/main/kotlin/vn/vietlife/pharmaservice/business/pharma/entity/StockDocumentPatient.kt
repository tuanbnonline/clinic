package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.config.enum.StockDocumentStatusEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*


@Entity
@Table(schema = "hms", name = "pharma_stock_document_patient")
class StockDocumentPatient(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(value = ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var psdDetailId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var unitId: UUID? = null,
    var requestQuantity: Double? = null,
    var quantity: Double? = null,
    var priceTypeId: UUID? = null,
    var priceSell: BigDecimal? = null,
    var pricePurchase: BigDecimal? = null,
    var priceBase: BigDecimal? = null,
    var priceSub: BigDecimal? = null,
    var totalCost: BigDecimal? = null,
    var totalSub: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var reasonDiscount: UUID? = null,
    var totalPayment: BigDecimal? = null,

    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Double? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Double? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Double? = null,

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
    @Type(StockDocumentStatusEnumType::class)
    @Column(columnDefinition = "hms.stock_document_status")
    var statusDocument: StockDocumentStatus? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()