package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionDetailRequest
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.feign.dto.request.pharma.AddNewPharmaToPres
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_prescription_detail")
data class ExamPrescriptionDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var prescriptionId: UUID? = null,
    var priceType: UUID? = null,
    var itemId: UUID? = null,
    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Int? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Int? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Int? = null,
    var unitUse: UUID? = null,
    var unitSell: UUID? = null,
    var duringDay: Int? = null,
    var totalQty: Long? = null,
    var routeId: UUID? = null,
    var guideUseText: String? = null,
    @Column(length = 1000)
    var note: String? = null,

    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var price: BigDecimal? = null,
    var totalAmount: BigDecimal? = null,
    var isFree: Boolean? = null,

    var docRef: UUID? = null,
) : BaseEntity() {
    constructor(prescriptionDetail: ExamPrescriptionDetailRequest, examId: UUID?, prescriptionId: UUID?) : this(
        id = null,
        examId = examId,
        prescriptionId = prescriptionId,
        priceType = prescriptionDetail.priceType,
        itemId = prescriptionDetail.itemId,
        morningDosageFrequencyId = prescriptionDetail.morningDosageFrequencyId,
        morningQtyPerDosage = prescriptionDetail.morningQtyPerDosage,
        noonDosageFrequencyId = prescriptionDetail.noonDosageFrequencyId,
        noonQtyPerDosage = prescriptionDetail.noonQtyPerDosage,
        eveningDosageFrequencyId = prescriptionDetail.eveningDosageFrequencyId,
        eveningQtyPerDosage = prescriptionDetail.eveningQtyPerDosage,
        unitUse = prescriptionDetail.unitUse,
        unitSell = prescriptionDetail.unitSell,
        duringDay = prescriptionDetail.duringDay,
        totalQty = prescriptionDetail.totalQty,
        routeId = prescriptionDetail.routeId,
        guideUseText = prescriptionDetail.guideUseText,
        note = prescriptionDetail.note,

        batchNumber = prescriptionDetail.batchNumber,
        expireDate = prescriptionDetail.expireDate,
        price = prescriptionDetail.price,
        totalAmount = prescriptionDetail.totalAmount,
        isFree = prescriptionDetail.isFree,

        docRef = prescriptionDetail.docRef,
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

        docRef = consumablePrescription.docRef,
    )

    fun toAddNewPharmaToPres(
        storageId: UUID,
        prescriptionDetailRequest: ExamPrescriptionDetailRequest?,
    ): AddNewPharmaToPres {
        return AddNewPharmaToPres(
            pharmaId = this.itemId
                ?: throw IllegalArgumentException("itemId (pharmaId) bắt buộc"),
            storageId = storageId,
            quantity = totalQty?.toDouble() ?: 0.0,
            presDetailId = this.id
                ?: throw IllegalArgumentException("presDetailId bắt buộc"),
            batchNumber = this.batchNumber ?: "",

            unitSell = this.unitSell,
            unitUse = this.unitUse,
            guideUseText = this.guideUseText,
            note = this.note,
//            qtyPerDosage = this.qtyPerDosage?.toDouble(),
            routeId = this.routeId,
//            dosageFrequencyId = this.dosageFrequencyId,

            expireDate = this.expireDate,
            priceCost = prescriptionDetailRequest?.priceCost,
            priceSell = prescriptionDetailRequest?.priceSell,
            pricePurchase = prescriptionDetailRequest?.pricePurchase,
            docRef = prescriptionDetailRequest?.docRef,
            docDate = prescriptionDetailRequest?.docDate,

            requestQuantity = totalQty?.toDouble() ?: 0.0,
            morningQtyPerDosage = prescriptionDetailRequest?.morningQtyPerDosage?.toDouble(),
            noonQtyPerDosage = prescriptionDetailRequest?.noonQtyPerDosage?.toDouble(),
            eveningQtyPerDosage = prescriptionDetailRequest?.eveningQtyPerDosage?.toDouble(),
            morningDosageFrequencyId = prescriptionDetailRequest?.morningDosageFrequencyId,
            noonDosageFrequencyId = prescriptionDetailRequest?.noonDosageFrequencyId,
            eveningDosageFrequencyId = prescriptionDetailRequest?.eveningDosageFrequencyId,
            duringDay = prescriptionDetailRequest?.duringDay?.toDouble(),
        )
    }
}