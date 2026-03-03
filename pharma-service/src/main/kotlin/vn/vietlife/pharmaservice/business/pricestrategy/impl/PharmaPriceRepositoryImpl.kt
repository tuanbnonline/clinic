package vn.vietlife.pharmaservice.business.pricestrategy.impl

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Repository
import vn.vietlife.pharmaservice.business.pricestrategy.PharmaPriceRepository
import vn.vietlife.pharmaservice.business.pricestrategy.PriceListInput
import vn.vietlife.pharmaservice.business.pricestrategy.PurchasePriceInput
import java.math.BigDecimal

@Repository
class PharmaPriceRepositoryImpl : PharmaPriceRepository {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    override fun getPharmaPriceByPriceList(
        condition: PriceListInput,
    ): BigDecimal? {

        val sql = """
            select price.price
            from system.sys_pharma_price_detail price
            where price.pharma_id = :pharmaId
              and price.type_price_id = :priceTypeId
        """

        val query = entityManager.createNativeQuery(sql)
            .setParameter("pharmaId", condition.pharmaId)
            .setParameter("priceTypeId", condition.priceTypeId)

        return query.resultList.firstOrNull() as? BigDecimal
    }

    override fun getPharmaPriceByPurchasePrice(
        condition: PurchasePriceInput,
    ): BigDecimal? {

        val sql = """
            select stock.price_sell
            from hms.storage_stock_quantity stock
            where stock.pharma_id = :pharmaId
              and (:batchNumber is null or stock.batch_number = :batchNumber)
              and (:storageId is null or stock.storage_id = :storageId)
            order by stock.price_sell
            limit 1
        """

        val query = entityManager.createNativeQuery(sql)
            .setParameter("pharmaId", condition.pharmaId)
            .setParameter("batchNumber", condition.batchNumber)
            .setParameter("storageId", condition.storageId)

        return query.resultList.firstOrNull() as? BigDecimal
    }
}