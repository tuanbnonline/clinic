package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.LackPharmaProjection
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastSummaryRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.QuantitiesPharmaProjection
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingSummary
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingSummaryDetail
import vn.vietlife.pharmaservice.business.stockForecasting.dto.response.StockForecastingsProjection
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting
import java.util.*

interface StockForecastingRepository : JpaRepository<StockForecasting, UUID> {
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
            ssq.name as storageRequestedName,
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
            left join system.sys_storage ssq on ssq.id = sf.storage_requested and ssq.is_deleted = false and ssq.is_active = true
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
        and (coalesce(:#{#search.status},null) is null or sf.status = cast(:#{#search.status?.name} as hms.stock_forecast_status))
        and (coalesce(:#{#search.code},null) is null or lower(sf.code) like concat('%',lower(:#{#search.code}),'%'))
    """, nativeQuery = true
    )
    fun search(search: SearchForecastingRequest, pageable: Pageable): Page<StockForecastingsProjection>
    fun findFirstByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): StockForecasting?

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
                    from hms.storage_stock_quantity ssq
                    where ssq.pharma_id = :pharmaId
                      and ssq.storage_id = :storageOrder
              ) as stockAmount,
             (select sum(coalesce(booking_value,0)) as stockAmount
                    from hms.storage_stock_booking ssq
                    where ssq.pharma_id = :pharmaId
                      and ssq.storage_id = :storageOrder
              ) as stockBooking
    """, nativeQuery = true
    )
    fun getQuantityPharma(pharmaId: UUID, storageOrder: UUID): QuantitiesPharmaProjection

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
            sf.storage_requested as storageRequested,
            ssr.name as storageRequestedName,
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
            sf.created_by as createdBy,
            sf.supplier_id as supplierId
        from hms.stock_forecasting sf
            left join system.sys_stock_period ssp on ssp.id = sf.stock_period_id
            left join system.sys_storage ss on ss.id = sf.storage_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_storage ssr on ssr.id = sf.storage_requested and ssr.is_deleted = false and ssr.is_active = true
            left join system.sys_employee se on se.id = sf.employee_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_pharma_type spt on spt.id = sf.pharma_type and spt.is_deleted = false and ss.is_active = true
        where sf.is_deleted = false
        and sf.id = :id
    """, nativeQuery = true
    )
    fun findDetailById(id: UUID): StockForecastingsProjection


    @Query(
        """    with storageOder as (select ssp.storage_child_id as childId
                 from system.sys_storage_parent ssp
                 where (coalesce(:#{#request.storageId}, null) is null or ssp.storage_parent_id = :#{#request.storageId})
                 )
            select sf.*,s.name as storageOrderName,e.full_name as employeeOrderName
            from hms.stock_forecasting sf
                left join system.sys_storage s on sf.storage_order = s.id and s.is_deleted = false
                left join system.sys_employee e on sf.employee_order = e.id and e.is_deleted = false
            where (coalesce(:#{#request.periodId},null) is null or sf.stock_period_id = :#{#request.periodId})
              and (coalesce(:#{#request.storageRequestId},null) is null or sf.storage_order = :#{#request.storageRequestId})
              and (coalesce(:#{#request.pharmaTypeId},null) is null or sf.pharma_type = :#{#request.pharmaTypeId})
              and (coalesce(:#{#request.storageId},null) is null or exists (
                select 1 from storageOder so
                where sf.storage_order = so.childId
            ))
            and ( sf.doc_ref is null)
            and sf.is_deleted = false
    """, nativeQuery = true
    )
    fun findAllForecastByStorageIdPeriodAndPharmaTypeInSummarySatellite(
        request: SearchForecastSummaryRequest,
    ): List<StockForecastingsProjection>


    @Query(
        """
        select  pharma_id as pharmaId,
                pharma.code as pharmaCode,
                pharma.name as pharmaName,
                sum(quantity) as forecastQuantity,
                sum(coalesce(quantity_approved,quantity)) as approvedQuantity,
                sfd.unit_id as unitId,
                unit.name as unitName
        from hms.stock_forecasting_detail sfd
             left join system.sys_pharma pharma
                       on pharma.id = sfd.pharma_id and pharma.is_active = true and pharma.is_deleted = false
             left join system.sys_category unit
                       on sfd.unit_id = unit.id and unit.is_active = true and unit.is_deleted = false
        where sfd.stock_forecasting_id in (:forecastIds)
        group by sfd.pharma_id,pharma.code, pharma.name, sfd.unit_id, unit.name
    """, nativeQuery = true
    )
    fun calculateSummarySatellite(forecastIds: List<UUID>): List<StockForecastingSummary>

    @Query(
        """
        select sf.storage_order as storageId,
         s.name as storageName,
          sf.code as stockForecastCode,
          sf.id as stockForecastId,
           p.name as pharmaName,
           p.code as pharmaCode,
            p.id as pharmaId,
            sfd.quantity as forecastQuantity,
            coalesce(sfd.quantity_approved,sfd.quantity) as approvedQuantity,
            sfd.stock_amount as stockQuantity,
            unit.id as unitId,
            unit.name as unitName
        from hms.stock_forecasting sf
                 left join system.sys_storage s on sf.storage_order = s.id and s.is_active = true and s.is_deleted = false
                 left join hms.stock_forecasting_detail sfd on sf.id = sfd.stock_forecasting_id
                 left join system.sys_pharma p on p.id = sfd.pharma_id
                 left join system.sys_category unit on sfd.unit_id = unit.id and unit.is_deleted = false
        where (coalesce(:#{#pharmaId},null) is null or sfd.pharma_id = :#{#pharmaId})
          and sf.id in (:forecastIds)
    """, nativeQuery = true
    )
    fun getDetailForecastByPharmaId(pharmaId: UUID?, forecastIds: List<UUID>): List<StockForecastingSummaryDetail>
    fun findAllByDocRefAndIsDeleted(docRef: UUID, isDeleted: Boolean): MutableList<StockForecasting>


    fun findByIdInAndIsDeletedFalse(ids: MutableCollection<UUID>): List<StockForecasting>


    fun findByDocRefAndIdNotInAndIsDeletedFalse(docRef: UUID, id: MutableCollection<UUID>): List<StockForecasting>

    @Query(
        """
        with stockTransfer as(
            select psdd.pharma_id, sum(quantity) as transfered
            from hms.pharma_stock_document psd
                join hms.pharma_stock_document_detail psdd on psdd.psd_id = psd.id and psdd.is_deleted = false and psdd.is_active = true
            where psd.stock_document_ref = :forecastId
            and psd.is_deleted = false
            and psd.is_active = true
            group by psdd.pharma_id
        )
        
        select  greatest(coalesce(sfd.quantity,0) - coalesce(stockTransfer.transfered,0), 0) as lackQuantity,
                p.id as pharmaId,
                p.name as pharmaName,
                p.code as pharmaCode,
                unit.name as unitName
        from hms.stock_forecasting sf
            join hms.stock_forecasting_detail sfd on sfd.stock_forecasting_id = sf.id
            left join stockTransfer on sfd.pharma_id = stockTransfer.pharma_id
            left join system.sys_pharma p on sfd.pharma_id = p.id and p.is_deleted = false and p.is_active = true
            left join system.sys_category unit on sfd.unit_id = unit.id and unit.is_deleted = false and unit.is_active = true
        where sf.id = :forecastId
        and sf.is_deleted = false
        and sf.is_active = true
    """, nativeQuery = true
    )
    fun getLackTransferPharma(forecastId: UUID): List<LackPharmaProjection>

    fun findByDocRefAndIsDeletedFalse(forecastTotalId: UUID): List<StockForecasting>


    @Query(
        """
        select sf.*,s.name as storageOrderName,e.full_name as employeeOrderName
        from hms.stock_forecasting sf
            left join system.sys_storage s on sf.storage_order = s.id and s.is_deleted = false
            left join system.sys_employee e on sf.employee_order = e.id and e.is_deleted = false
        where sf.is_deleted = false
        and (coalesce(:#{#forecastTotalId},null) is null or sf.doc_ref = :#{#forecastTotalId})
    """, nativeQuery = true
    )
    fun getAllForecastByDocRefId(forecastTotalId: UUID): List<StockForecastingsProjection>
}