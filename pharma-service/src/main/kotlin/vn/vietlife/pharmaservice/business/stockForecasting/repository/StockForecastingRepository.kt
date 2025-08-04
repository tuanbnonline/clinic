package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.QuantitiesPharmaProjection
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingsProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting

interface StockForecastingRepository : JpaRepository<StockForecasting, Long> {
    @Query(
        """
        select 
            sf.id as id,
            sf.code as code,
            sf.stock_period_id as stockPeriodId,
            ssp.value as stockPeriodValue,
            sf.date as date,
            sf.time as time,
            sf.purpose_id as purposeId,
            sf.storage_order as storageOrder,
            ss.name as storageOrderName,
            sf.employee_order as employeeOrder,
            se.full_name as employeeOrderName,
            sf.pharma_type as pharmaType,
            spt.name as pharmaTypeName,
            sf.status as status,
            sf.suggestion_date as suggestionDate,
            sf.approve_id as approveId,
            sf.approve_name as approveName,
            sf.approve_date as approveDate,
            sf.approve_time as approveTime,
            sf.note as note,
            sf.is_active as isActive,
            sf.is_deleted as isDeleted,
            sf.created_at as createdAt,
            sf.created_by as createdBy
        from hms.stock_forecasting sf
            left join system.sys_stock_period ssp on ssp.id = sf.stock_period_id
            left join system.sys_storage ss on ss.id = sf.storage_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_employee se on se.id = sf.employee_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_pharma_type spt on spt.id = sf.pharma_type and spt.is_deleted = false and ss.is_active = true
            
        where sf.is_deleted = false
        and (coalesce(:#{#search.storageId},null) is null or sf.storage_order = :#{#search.storageId})
        and (coalesce(:#{#search.pharmaType},null) is null or sf.pharma_type = :#{#search.pharmaType})
        and (coalesce(:#{#search.fromDate},null) is null 
            or ( :#{#search.fromDate} <= sf.date)
        )
        and (coalesce(:#{#search.toDate},null) is null 
            or ( :#{#search.toDate} >= sf.date) 
        )
        and (coalesce(:#{#search.fromApproveDate},null) is null 
            or ( :#{#search.fromApproveDate} <= sf.approve_date)
        )
        and (coalesce(:#{#search.toApproveDate},null) is null 
            or ( :#{#search.toApproveDate} >= sf.approve_date)
        )
        and (coalesce(:#{#search.isActive},null) is null or sf.is_active = :#{#search.isActive})
        and (coalesce(:#{#search.status},null) is null or sf.status = :#{#search.status})
        and (coalesce(:#{#search.code},null) is null or lower(sf.code) like concat('%',lower(:#{#search.code}),'%'))
    """, nativeQuery = true
    )
    fun search(search: SearchForecastingRequest, pageable: Pageable): Page<StockForecastingsProjection>
    fun findFirstByIdAndIsDeleted(id: Long, isDeleted: Boolean = false): StockForecasting?

    @Query(
        """
        select (select quantity as base
                from system.sys_storage_norm ssn
                where ssn.is_deleted = false
                  and ssn.is_active = true
                  and ssn.pharma_id = :pharmaId
                  and ssn.storage_id = :storageOrder
                  )   as stockBase,
               (select sum(coalesce(quantity,0)) as stockAmount
                    from storage_stock_quantity ssq
                    where ssq.pharma_id = :pharmaId
                      and ssq.storage_id = :storageOrder
              ) as stockAmount
    """, nativeQuery = true
    )
    fun getQuantityPharma(pharmaId: Long, storageOrder: Long): QuantitiesPharmaProjection

    @Query(
        """
        select 
            sf.id as id,
            sf.code as code,
            sf.stock_period_id as stockPeriodId,
            ssp.value as stockPeriodValue,
            sf.date as date,
            sf.time as time,
            sf.purpose_id as purposeId,
            sf.storage_order as storageOrder,
            ss.name as storageOrderName,
            sf.employee_order as employeeOrder,
            se.full_name as employeeOrderName,
            sf.pharma_type as pharmaType,
            spt.name as pharmaTypeName,
            sf.status as status,
            sf.suggestion_date as suggestionDate,
            sf.approve_id as approveId,
            sf.approve_name as approveName,
            sf.approve_date as approveDate,
            sf.approve_time as approveTime,
            sf.note as note,
            sf.is_active as isActive,
            sf.is_deleted as isDeleted,
            sf.created_at as createdAt,
            sf.created_by as createdBy
        from hms.stock_forecasting sf
            left join system.sys_stock_period ssp on ssp.id = sf.stock_period_id
            left join system.sys_storage ss on ss.id = sf.storage_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_employee se on se.id = sf.employee_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_pharma_type spt on spt.id = sf.pharma_type and spt.is_deleted = false and ss.is_active = true
        where sf.is_deleted = false
        and sf.id = :id
    """, nativeQuery = true
    )
    fun findDetailById(id: Long): StockForecastingsProjection
}