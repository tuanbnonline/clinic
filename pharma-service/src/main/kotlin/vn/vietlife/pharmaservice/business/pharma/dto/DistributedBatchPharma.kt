package vn.vietlife.pharmaservice.business.pharma.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class DistributedBatchPharma(
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var quantity: Double? = null,
    var expireDate: LocalDate? = null,
)
