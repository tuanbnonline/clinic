package vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres

import org.jetbrains.annotations.NotNull
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import java.math.BigDecimal

data class StockPresDetailItemRequest(
    //From Form add
    @field:NotNull
    var pharmaId: Long,
    var requestQuantity: Double? = null,
    @field:NotNull
    var quantity: Double,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var reasonDiscount: Long? = null,
    var routeId: Long? = null,
    var dosageFrequencyId: Long? = null,
    var qtyPerDosage: Double? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var note: String? = null,
    var guideUserText: String? = null,
    //For distribute batch
    @field:NotNull
    var storageId: Long,
    //For stock document
    @field:NotNull
    var psdId: Long,

    var patientId: Long? = null,

    ) {

    fun toStockDocumentDetail(): StockDocumentDetail {
        return StockDocumentDetail(
            pharmaId = this.pharmaId,
            requestQuantity = this.requestQuantity?.toLong(),
            quantity = this.quantity,
            discountRate = this.discountRate,
            discountValue = this.discountValue,
            vatRate = this.vatRate,
            vatValue = this.vatValue,
            psdId = this.psdId,
        )
    }

    fun toStockDocumentPatient(psdDetailId: Long): StockDocumentPatient {
        return StockDocumentPatient(
            pharmaId = this.pharmaId,
            requestQuantity = this.requestQuantity?.toLong(),
            quantity = this.quantity,
            discountRate = this.discountRate,
            discountValue = this.discountValue,
            reasonDiscount = this.reasonDiscount,
            routeId = this.routeId,
            dosageFrequencyId = this.dosageFrequencyId,
            qtyPerDosage = this.qtyPerDosage,
            vatRate = this.vatRate,
            vatValue = this.vatValue,
            note = this.note,
            guideUserText = this.guideUserText,
            psdDetailId = psdDetailId,
        )
    }
}