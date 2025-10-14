package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionDetailRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "exam_prescription_detail")
data class ExamPrescriptionDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var prescriptionId: UUID? = null,
    var priceType: UUID? = null,
    var itemId: UUID? = null,
    var frequencyQuantity: Int? = null,
    var dosageFrequencyId: UUID? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var unitSell: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: Double? = null,
    var totalAmount: Double? = null,
    var isFree: Boolean? = null,
) : BaseEntity() {
    constructor(prescriptionDetail: ExamPrescriptionDetailRequest, examId: UUID?, prescriptionId: UUID?) : this(
        id = null,
        examId = examId,
        prescriptionId = prescriptionId,
        priceType = prescriptionDetail.priceType,
        itemId = prescriptionDetail.itemId,
        frequencyQuantity = prescriptionDetail.frequencyQuantity,
        dosageFrequencyId = prescriptionDetail.dosageFrequencyId,
        qtyPerDosage = prescriptionDetail.qtyPerDosage,
        unitUse = prescriptionDetail.unitUse,
        unitSell = prescriptionDetail.unitSell,
        duringDay = prescriptionDetail.duringDay,
        totalQty = prescriptionDetail.totalQty,
        routeId = prescriptionDetail.routeId,
        guideUseText = prescriptionDetail.guideUseText,
        note = prescriptionDetail.note,
    )

    constructor(consumablePrescription: ExamPrescriptionConsumableRequest, examId: UUID?, prescriptionId: UUID?) : this(
        id = null,
        examId = examId,
        prescriptionId = prescriptionId,
        priceType = consumablePrescription.priceType,
        itemId = consumablePrescription.itemId,
        unitUse = consumablePrescription.unitUse,
        totalQty = consumablePrescription.totalQty,
        guideUseText = consumablePrescription.guideUseText,
        note = consumablePrescription.note,

        batchNumber = consumablePrescription.batchNumber,
        expireDate = consumablePrescription.expireDate,
        price = consumablePrescription.price,
        totalAmount = consumablePrescription.totalAmount,
        isFree = consumablePrescription.isFree,
    )
}