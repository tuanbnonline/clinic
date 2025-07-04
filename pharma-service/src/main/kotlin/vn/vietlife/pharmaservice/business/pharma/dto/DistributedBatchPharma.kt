package vn.vietlife.pharmaservice.business.pharma.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class DistributedBatchPharma(
    var storageId: Long,
    var pharmaId: Long,
    var batchNumber: String,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var quantity: Double,
    var expireDate: LocalDateTime? = null,
)
