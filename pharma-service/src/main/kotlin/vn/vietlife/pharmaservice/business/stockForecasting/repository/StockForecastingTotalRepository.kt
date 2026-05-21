package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.WarehouseType
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchSatelliteSummaryList
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingTotalProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingTotal
import java.util.*

interface StockForecastingTotalRepository : JpaRepository<StockForecastingTotal, UUID> {
    @Query(
        """
       select sft.*,pt.name as pharmaTypeName,sp.value as stockPeriodValue,
            e.full_name as employeeName
        from hms.stock_forecasting_total sft
            left join system.sys_pharma_type pt on sft.pharma_type = pt.id and pt.is_active = true and pt.is_deleted = false
            left join system.sys_stock_period sp on sft.stock_period_id = sp.id
            left join system.sys_storage ss on ss.id = sft.storage_id
            left join system.sys_employee e on sft.employee_id = e.id
        where (coalesce(:#{#search.periodId},null) is null or sft.stock_period_id = :#{#search.periodId} )
        and (coalesce(:#{#search.pharmaTypeId},null) is null or sft.pharma_type = :#{#search.pharmaTypeId} )
        and (coalesce(:#{#search.status},null) is null or sft.status =cast( :#{#search.status} as hms.stock_forecasting_total_status))
        and (coalesce(:#{#search.approveDateFrom},null) is null or sft.approve_date >= :#{#search.approveDateFrom})
        and (coalesce(:#{#search.approveDateTo},null) is null or sft.approve_date <= :#{#search.approveDateTo})
        and ss.storage_type in  (cast (:#{#pharmacyType.name()} as system.warehouse_type),cast (:#{#satelliteType.name()} as system.warehouse_type))
        
    """, nativeQuery = true
    )
    fun searchSatellite(
        search: SearchSatelliteSummaryList,
        pageable: Pageable,
        pharmacyType: WarehouseType = WarehouseType.PHARMACY_WAREHOUSE,
        satelliteType: WarehouseType = WarehouseType.SATELLITE_WAREHOUSE,
    ): Page<StockForecastingTotalProjection>


    @Query(
        """
       select sft.*,pt.name as pharmaTypeName,sp.value as stockPeriodValue,
            e.full_name as employeeName
            
        from hms.stock_forecasting_total sft
            left join system.sys_pharma_type pt on sft.pharma_type = pt.id and pt.is_active = true and pt.is_deleted = false
            left join system.sys_stock_period sp on sft.stock_period_id = sp.id
            left join system.sys_storage ss on ss.id = sft.storage_id
            left join system.sys_employee e on e.id = sft.employee_id
            
        where (coalesce(:#{#search.periodId},null) is null or sft.stock_period_id = :#{#search.periodId} )
        and (coalesce(:#{#search.pharmaTypeId},null) is null or sft.pharma_type = :#{#search.pharmaTypeId} )
        and (coalesce(:#{#search.status},null) is null or sft.status =cast( :#{#search.status} as hms.stock_forecasting_total_status))
        and (coalesce(:#{#search.approveDateFrom},null) is null or sft.approve_date >= :#{#search.approveDateFrom})
        and (coalesce(:#{#search.approveDateTo},null) is null or sft.approve_date <= :#{#search.approveDateTo})
        and ss.storage_type = cast (:#{#type.name()} as system.warehouse_type)
    """, nativeQuery = true
    )
    fun searchCentral(
        search: SearchSatelliteSummaryList,
        pageable: Pageable,
        type: WarehouseType = WarehouseType.CENTRAL_WAREHOUSE
    ): Page<StockForecastingTotalProjection>

    fun findFirstByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): StockForecastingTotal?
}