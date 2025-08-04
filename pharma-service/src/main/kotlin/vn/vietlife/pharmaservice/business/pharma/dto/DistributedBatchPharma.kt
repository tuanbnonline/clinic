package vn.vietlife.pharmaservice.business.pharma.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class DistributedBatchPharma(
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var quantity: Double? = null,
    var expireDate: LocalDateTime? = null,
)
