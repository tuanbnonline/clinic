package vn.vietlife.pharmaservice.business.pharma.dto.request

import vn.vietlife.core.constant.PharmaPriceType
import vn.vietlife.pharmaservice.business.pricestrategy.PriceListInput
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategyInput
import vn.vietlife.pharmaservice.business.pricestrategy.PurchasePriceInput
import java.util.*

data class PharmaPriceRequest(
    val pharmaId: UUID,
    val quantity: Double? = null,
    val priceTypeId: UUID? = null,
    val batchNumber: String? = null,
    val storageId: UUID? = null,
) {
    fun toInput(type: PharmaPriceType): PriceStrategyInput =
        when (type) {
            PharmaPriceType.PURCHASE_PRICE -> PurchasePriceInput(
                pharmaId = pharmaId,
                batchNumber = batchNumber,
                storageId = storageId
            )

            PharmaPriceType.PRICE_LIST -> PriceListInput(
                pharmaId = pharmaId,
                priceTypeId = priceTypeId!!,
            )
        }

}
