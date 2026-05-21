package vn.vietlife.pharmaservice.business.pharma.dto.request.storageperiodbeginning

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StoragePeriodBeginningRequest(
    val storageId: UUID,
    val code: String,
    val details: List<StockStoragePeriodBeginningItemRequest> = emptyList(),
) {
    fun toStockDocument(): StockDocument {
        return StockDocument(
            storageInId = storageId,
            code = code,
        )
    }


}

data class StockStoragePeriodBeginningItemRequest(
    var storageId: UUID,
    var pharmaId: UUID,
    var unitId: UUID,
    var batchNumber: String,
    var pricePurchase: BigDecimal,
    var priceCost: BigDecimal,
    var priceSell: BigDecimal,
    var quantity: Double,
    var expireDate: LocalDate,
)