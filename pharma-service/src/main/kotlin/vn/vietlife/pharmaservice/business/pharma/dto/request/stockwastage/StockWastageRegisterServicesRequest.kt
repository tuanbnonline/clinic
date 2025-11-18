package vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockWastageRegisterServicesRequest(
    var registerServices: List<RegisterServiceInfo> = emptyList(),
    val general: StockWastageRegisterServicesGeneral? = null,
    var items: List<StockWastageRegisterServicesItem> = emptyList(),
)

data class StockWastageRegisterServicesItem(
    var pharmaType: UUID? = null,
    var registerType: UUID? = null,
    var priceType: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var quantity: Double? = null,
    var quantityBase: Double? = null,
    var unit: UUID? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var docReceiptId: UUID? = null,
    var docRef: UUID? = null,
    var priceSell: BigDecimal? = null,
    var expireDate: LocalDate? = null,
    var noFee: Boolean? = null,
    var guide: String? = null,
    var note: String? = null,
)

data class StockWastageRegisterServicesGeneral(
    var storageId: UUID? = null,
    var pharmaTypeId: UUID? = null,
)

data class RegisterServiceInfo(
    var serviceTypeCode: String? = null,
    var registerServiceId: UUID? = null,
)