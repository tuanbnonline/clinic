package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionDetailRequest
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate

@Entity
@Table(name = "his_exam_prescription_detail")
data class ExamPrescriptionDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var prescriptionId: Long? = null,
    var priceType: Long? = null,
    var itemId: Long? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Int? = null,
    var unitUse: Long? = null,
    var unitSell: Long? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: Long? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: Double? = null,
    var totalAmount: Double? = null,
    var isFree: Boolean? = null,
) : BaseEntity() {
    constructor(prescriptionDetail: ExamPrescriptionDetailRequest, examId: Long?, prescriptionId: Long?) : this(
        id = null,
        examId = examId,
        prescriptionId = prescriptionId,
        priceType = prescriptionDetail.priceType,
        itemId = prescriptionDetail.itemId,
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

    constructor(consumablePrescription: ExamPrescriptionConsumableRequest, examId: Long?, prescriptionId: Long?) : this(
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