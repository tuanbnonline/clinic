package vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class AddNewPharmaToPresRequest(
    var pharmaId: UUID,
    var storageId: UUID,
    var quantity: Double,
    var presId: UUID,
    var presDetailId: UUID,
    var batchNumber: String,

    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
    var expireDate: LocalDate? = null,


    //More info
    var unitSell: UUID? = null,
    var unitUse: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,
    var qtyPerDosage: Double? = null,
    var routeId: UUID? = null,
    var dosageFrequencyId: UUID? = null,
)

data class DeletePharmaFromPresRequest(
    var pharmaId: UUID,
    var storageId: UUID,
    var presId: UUID,
    var quantity: Double,
    var batchNumber: String,
    var presDetailId: UUID,
)
