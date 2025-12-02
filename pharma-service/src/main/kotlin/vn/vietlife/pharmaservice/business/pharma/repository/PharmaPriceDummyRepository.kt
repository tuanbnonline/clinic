package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharma
import vn.vietlife.pharmaservice.business.pricestrategy.PriceListInput
import vn.vietlife.pharmaservice.business.pricestrategy.PurchasePriceInput
import java.math.BigDecimal
import java.util.*

interface PharmaPriceDummyRepository : JpaRepository<FeePharma, UUID> {
    @Query(
        """
        select price.price
        from system.sys_pharma_price_detail price
        where price.pharma_id = :#{#condition.pharmaId}
        and price.type_price_id = :#{#condition.priceTypeId}
    """, nativeQuery = true
    )
    fun getPharmaPriceByPriceList(condition: PriceListInput): BigDecimal

    @Query(
        """
        select stock.price_sell
        from hms.storage_stock_quantity stock
        where stock.pharma_id = :#{#condition.pharmaId}
        and (coalesce(:#{#condition.batchNumber},null) is null or stock.batch_number = :#{#condition.batchNumber})
        and (coalesce(:#{#condition.storageId},null) is null or stock.storage_id = :#{#condition.storageId})
        order by stock.price_sell
        limit 1
    """, nativeQuery = true
    )
    fun getPharmaPriceByPurchasePrice(condition: PurchasePriceInput): BigDecimal
}