package vn.vietlife.pharmaservice.business.pharma.dto

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class DistributedBatchPharma(
    var storageId: UUID,
    var pharmaId: UUID,
    var batchNumber: String,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    //Đây là docRef trong storage stock quantity, la id phieu nhap
    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,
) {
    fun toStockDocumentDetail(psdId: UUID, presDetailId: UUID? = null): StockDocumentDetail {
        return StockDocumentDetail(
            psdId = psdId,
            pharmaId = this.pharmaId,
            batchNumber = this.batchNumber,
            pricePurchase = this.pricePurchase,
            priceCost = this.priceCost,
            priceSell = this.priceSell,
            docReceiptId = this.docRef,
            quantity = this.quantity,
            expireDate = this.expireDate,
            totalPayment = priceSell?.mulMC(BigDecimal.valueOf(quantity ?: 0.0)),
            presDetailId = presDetailId
        )
    }
}
