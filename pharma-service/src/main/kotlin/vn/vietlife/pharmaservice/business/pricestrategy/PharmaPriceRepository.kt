package vn.vietlife.pharmaservice.business.pricestrategy

import java.math.BigDecimal

interface PharmaPriceRepository {

    fun getPharmaPriceByPriceList(
        condition: PriceListInput,
    ): BigDecimal?

    fun getPharmaPriceByPurchasePrice(
        condition: PurchasePriceInput,
    ): BigDecimal?
}