package vn.vietlife.pharmaservice.business.pricestrategy

import java.util.*

sealed interface PriceStrategyInput

data class PriceListInput(val pharmaId: UUID, val priceTypeId: UUID) : PriceStrategyInput
data class PurchasePriceInput(val pharmaId: UUID, val batchNumber: String? = null, val storageId: UUID? = null) :
    PriceStrategyInput

