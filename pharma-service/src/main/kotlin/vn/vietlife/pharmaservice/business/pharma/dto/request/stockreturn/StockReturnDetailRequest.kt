package vn.vietlife.pharmaservice.business.pharma.dto.request.stockreturn

import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockReturnDetailRequest(
    var date: LocalDate? = LocalDate.now(),
    var purposeId: UUID? = null,
    //Số series
    var series: String? = null,
    //Số hóa đơn
    var invoiceNum: String? = null,

    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,

    var storageOutId: UUID? = null,
    var storageInId: UUID? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,

    var goodsReceiverId: UUID? = null,
    var goodsReceiverName: String? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,

    @field:NotNull
    var stockDocumentRef: UUID? = null,

    var stockReturnItems: List<StockReturnDetailItemRequest> = emptyList(),
) {
    fun toStockDocument(): StockDocument {
        return StockDocument(
            date = date,
            purposeId = purposeId,
            storageOutId = storageOutId,
            storageInId = storageInId,
            pharmaTypeId = pharmaTypeId,
            status = status,
            stockDocumentRef = stockDocumentRef,
            invoiceNum = invoiceNum,
            series = series,
            vatRate = vatRate,
            vatValue = vatValue,
            otherTaxRate = otherTaxRate,
            otherTaxValue = otherTaxValue,
        )
    }

}

data class StockReturnDetailItemRequest(
    var id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    @field:NotNull
    var batchNumber: String? = null,
    var unitId: UUID? = null,
    @field:Min(0)
    var returnQuantity: Int? = null,
    var docReceiptId: UUID? = null,
    var psdId: UUID? = null,

    )