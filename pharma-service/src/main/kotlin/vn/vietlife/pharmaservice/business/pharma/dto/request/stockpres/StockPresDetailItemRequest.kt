package vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres

import org.jetbrains.annotations.NotNull
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import java.math.BigDecimal
import java.util.*

data class StockPresDetailItemRequest(
    //From Form add
    @field:NotNull
    var pharmaId: UUID,
    var requestQuantity: Double? = null,
    var unitId: UUID? = null,
    @field:NotNull
    var quantity: Double,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var reasonDiscount: UUID? = null,
    var routeId: UUID? = null,

    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Double? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Double? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Double? = null,
    var duringDay: Long? = null,
//    var vatRate: Double? = null,
//    var vatValue: BigDecimal? = null,
    var note: String? = null,
    var guideUserText: String? = null,
    //For distribute batch
    @field:NotNull
    var storageId: UUID,
    //For stock document
    @field:NotNull
    var psdId: UUID,

    var patientId: UUID? = null,

    ) {

    fun toStockDocumentDetail(): StockDocumentDetail {
        return StockDocumentDetail(
            pharmaId = this.pharmaId,
            requestQuantity = this.requestQuantity,
            quantity = this.quantity,
            discountRate = this.discountRate,
            discountValue = this.discountValue,
            psdId = this.psdId,
        )
    }

    fun toStockDocumentPatient(psdDetailId: UUID): StockDocumentPatient {
        return StockDocumentPatient(
            pharmaId = this.pharmaId,
            requestQuantity = this.requestQuantity,
            quantity = this.quantity,
            discountRate = this.discountRate,
            discountValue = this.discountValue,
            reasonDiscount = this.reasonDiscount,
            routeId = this.routeId,

            morningDosageFrequencyId = this.morningDosageFrequencyId,
            morningQtyPerDosage = this.morningQtyPerDosage,
            noonDosageFrequencyId = this.noonDosageFrequencyId,
            noonQtyPerDosage = this.noonQtyPerDosage,
            eveningDosageFrequencyId = this.eveningDosageFrequencyId,
            eveningQtyPerDosage = this.eveningQtyPerDosage,
            duringDay = this.duringDay,
//            vatRate = this.vatRate,
//            vatValue = this.vatValue,
            note = this.note,
            guideUserText = this.guideUserText,
            psdDetailId = psdDetailId,
        )
    }
}