package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchSatelliteSummaryList
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingTotalProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotal
import java.util.*

interface StockForecastingTotalRepository : JpaRepository<StockForecastingTotal, UUID> {
    @Query(
        """
       SELECT sft.*,pt.name AS pharmaTypeName,sp.value AS stockPeriodValue
        FROM hms.stock_forecasting_total sft
            LEFT JOIN system.sys_pharma_type pt ON sft.pharma_type = pt.id AND pt.is_active = true AND pt.is_deleted = false
            LEFT JOIN system.sys_stock_period sp ON sft.stock_period_id = sp.id
            LEFT JOIN system.sys_storage ss ON ss.id = sft.storage_id
        WHERE (COALESCE(:#{#search.periodId}, NULL) IS NULL OR sft.stock_period_id = :#{#search.periodId})
        AND (COALESCE(:#{#search.pharmaTypeId}, NULL) IS NULL OR sft.pharma_type = :#{#search.pharmaTypeId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sft.status =CAST( :#{#search.status} AS hms.stock_forecasting_total_status))
        AND (COALESCE(:#{#search.approveDateFrom}, NULL) IS NULL OR sft.approve_date >= :#{#search.approveDateFrom})
        AND (COALESCE(:#{#search.approveDateTo}, NULL) IS NULL OR sft.approve_date <= :#{#search.approveDateTo})
        AND ss.storage_type in  (cast ('PHARMACY_WAREHOUSE' AS system.warehouse_type),cast ('SATELLITE_WAREHOUSE' AS system.warehouse_type))
        
    """, nativeQuery = true
    )
    fun searchSatellite(search: SearchSatelliteSummaryList, pageable: Pageable): Page<StockForecastingTotalProjection>


    @Query(
        """
       SELECT sft.*,pt.name AS pharmaTypeName,sp.value AS stockPeriodValue
        FROM hms.stock_forecasting_total sft
            LEFT JOIN system.sys_pharma_type pt ON sft.pharma_type = pt.id AND pt.is_active = true AND pt.is_deleted = false
            LEFT JOIN system.sys_stock_period sp ON sft.stock_period_id = sp.id
            LEFT JOIN system.sys_storage ss ON ss.id = sft.storage_id
        WHERE (COALESCE(:#{#search.periodId}, NULL) IS NULL OR sft.stock_period_id = :#{#search.periodId})
        AND (COALESCE(:#{#search.pharmaTypeId}, NULL) IS NULL OR sft.pharma_type = :#{#search.pharmaTypeId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sft.status =CAST( :#{#search.status} AS hms.stock_forecasting_total_status))
        AND (COALESCE(:#{#search.approveDateFrom}, NULL) IS NULL OR sft.approve_date >= :#{#search.approveDateFrom})
        AND (COALESCE(:#{#search.approveDateTo}, NULL) IS NULL OR sft.approve_date <= :#{#search.approveDateTo})
        AND ss.storage_type = cast ('CENTRAL_WAREHOUSE' AS system.warehouse_type)
    """, nativeQuery = true
    )
    fun searchCentral(search: SearchSatelliteSummaryList, pageable: Pageable): Page<StockForecastingTotalProjection>

    fun findFirstByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): StockForecastingTotal?
}