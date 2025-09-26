package vn.vietlife.pharmaservice.business.pharma.dto

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.utils.number.mulMC
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class DistributedBatchPharma(
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,
) {
    fun toStockDocumentDetail(psdId: UUID): StockDocumentDetail {
        return StockDocumentDetail(
            psdId = psdId,
            pharmaId = this.pharmaId,
            batchNumber = this.batchNumber,
            pricePurchase = this.pricePurchase,
            priceCost = this.priceCost,
            priceSell = this.priceSell,
            docRef = this.docRef,
            quantity = this.quantity,
            expireDate = this.expireDate,
            totalPayment = priceSell?.mulMC(BigDecimal.valueOf(quantity ?: 0.0))
        )
    }
}
