package vn.vietlife.pharmaservice.business.stockForecasting.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.ForecastType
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
        SELECT 
            sf.id AS id,
            sf.code AS code,
            sf.stock_period_id AS stockPeriodId,
            ssp.value AS stockPeriodValue,
            sf.date AS date,
            sf.time AS time,
            sf.purpose_id AS purposeId,
            sf.storage_order AS storageOrder,
            ss.name AS storageOrderName,
            sf.employee_order AS employeeOrder,
            se.full_name AS employeeOrderName,
            sf.pharma_type AS pharmaType,
            spt.name AS pharmaTypeName,
            sf.status AS status,
            sf.suggestion_date AS suggestionDate,
            sf.approve_id AS approveId,
            sf.approve_name AS approveName,
            sf.approve_date AS approveDate,
            sf.approve_time AS approveTime,
            sf.note AS note,
            sf.is_active AS isActive,
            sf.is_deleted AS isDeleted,
            sf.created_at AS createdAt,
            sf.created_by AS createdBy
        FROM hms.stock_forecasting sf
            LEFT JOIN system.sys_stock_period ssp ON ssp.id = sf.stock_period_id
            LEFT JOIN system.sys_storage ss ON ss.id = sf.storage_order AND ss.is_deleted = false AND ss.is_active = true
            LEFT JOIN system.sys_employee se ON se.id = sf.employee_order AND ss.is_deleted = false AND ss.is_active = true
            LEFT JOIN system.sys_pharma_type spt ON spt.id = sf.pharma_type AND spt.is_deleted = false AND ss.is_active = true
            
        WHERE sf.is_deleted = false
        AND (COALESCE(:#{#search.storageId}, NULL) IS NULL OR sf.storage_order = :#{#search.storageId})
        AND (COALESCE(:#{#search.pharmaType}, NULL) IS NULL OR sf.pharma_type = :#{#search.pharmaType})
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL 
            OR ( :#{#search.fromDate} <= sf.date)
        )
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL 
            OR ( :#{#search.toDate} >= sf.date) 
        )
        AND (COALESCE(:#{#search.fromApproveDate}, NULL) IS NULL 
            OR ( :#{#search.fromApproveDate} <= sf.approve_date)
        )
        AND (COALESCE(:#{#search.toApproveDate}, NULL) IS NULL 
            OR ( :#{#search.toApproveDate} >= sf.approve_date)
        )
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR sf.is_active = :#{#search.isActive})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sf.status = :#{#search.status})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(sf.code) ILIKE LOWER(CONCAT('%', :#{#search.code}, '%')))
    """, nativeQuery = true
    )
    fun search(search: SearchForecastingRequest, pageable: Pageable): Page<StockForecastingsProjection>
    fun findFirstByIdAndIsDeleted(id: UUID, isDeleted: Boolean = false): StockForecasting?

    @Query(
        """
        SELECT (SELECT quantity AS base
                FROM system.sys_storage_norm ssn
                WHERE ssn.is_deleted = false
                  AND ssn.is_active = true
                  AND ssn.pharma_id = :pharmaId
                  AND ssn.storage_id = :storageOrder
                  )   as stockBase,
               (SELECT sum(COALESCE(quantity,0)) AS stockAmount
                    FROM storage_stock_quantity ssq
                    WHERE ssq.pharma_id = :pharmaId
                      AND ssq.storage_id = :storageOrder
              ) AS stockAmount
    """, nativeQuery = true
    )
    fun getQuantityPharma(pharmaId: UUID, storageOrder: UUID): QuantitiesPharmaProjection

    @Query(
        """
        SELECT 
            sf.id AS id,
            sf.code AS code,
            sf.stock_period_id AS stockPeriodId,
            ssp.value AS stockPeriodValue,
            sf.date AS date,
            sf.time AS time,
            sf.purpose_id AS purposeId,
            sf.storage_order AS storageOrder,
            ss.name AS storageOrderName,
            sf.employee_order AS employeeOrder,
            se.full_name AS employeeOrderName,
            sf.pharma_type AS pharmaType,
            spt.name AS pharmaTypeName,
            sf.status AS status,
            sf.suggestion_date AS suggestionDate,
            sf.approve_id AS approveId,
            sf.approve_name AS approveName,
            sf.approve_date AS approveDate,
            sf.approve_time AS approveTime,
            sf.note AS note,
            sf.is_active AS isActive,
            sf.is_deleted AS isDeleted,
            sf.created_at AS createdAt,
            sf.created_by AS createdBy
        FROM hms.stock_forecasting sf
            LEFT JOIN system.sys_stock_period ssp ON ssp.id = sf.stock_period_id
            LEFT JOIN system.sys_storage ss ON ss.id = sf.storage_order AND ss.is_deleted = false AND ss.is_active = true
            LEFT JOIN system.sys_employee se ON se.id = sf.employee_order AND ss.is_deleted = false AND ss.is_active = true
            LEFT JOIN system.sys_pharma_type spt ON spt.id = sf.pharma_type AND spt.is_deleted = false AND ss.is_active = true
        WHERE sf.is_deleted = false
        AND sf.id = :id
    """, nativeQuery = true
    )
    fun findDetailById(id: UUID): StockForecastingsProjection


    @Query(
        """    with storageOder AS (SELECT ssp.storage_child_id AS childId
                 FROM system.sys_storage_parent ssp
                 WHERE (COALESCE(:#{#request.storageId}, NULL) IS NULL OR ssp.storage_parent_id = :#{#request.storageId})
                 )
            SELECT *
            FROM hms.stock_forecasting sf
            WHERE (COALESCE(:#{#request.periodId}, NULL) IS NULL OR sf.stock_period_id = :#{#request.periodId})
              AND (COALESCE(:#{#request.pharmaTypeId}, NULL) IS NULL OR sf.pharma_type = :#{#request.pharmaTypeId})
              AND (COALESCE(:#{#request.storageId}, NULL) IS NULL OR exists (
                SELECT 1 FROM storageOder so
                WHERE sf.storage_order = so.childId
            ))
            AND (:#{#request.inEditView} = true or  sf.doc_ref is null)
            AND sf.type = CAST(:type AS hms.forecast_type )
            AND sf.is_deleted = false
    """, nativeQuery = true
    )
    fun findAllForecastByStorageIdPeriodAndPharmaTypeInSummarySatellite(
        request: SearchForecastSummaryRequest,
        type: String = ForecastType.REQUEST.name,
    ): List<StockForecastingsProjection>


    @Query(
        """
        select  pharma_id AS pharmaId,
                pharma.code AS pharmaCode,
                pharma.name AS pharmaName,
                sum(quantity) AS forecastQuantity,
                sfd.unit_id AS unitId,
                unit.name AS unitName
        FROM stock_forecasting_detail sfd
             LEFT JOIN system.sys_pharma pharma
                       ON pharma.id = sfd.pharma_id AND pharma.is_active = true AND pharma.is_deleted = false
             LEFT JOIN system.sys_category unit
                       ON sfd.unit_id = unit.id AND unit.is_active = true AND unit.is_deleted = false
        WHERE sfd.stock_forecasting_id IN (:forecastIds)
        GROUP BY sfd.pharma_id,pharma.code, pharma.name, sfd.unit_id, unit.name
    """, nativeQuery = true
    )
    fun calculateSummarySatellite(forecastIds: List<UUID>): List<StockForecastingSummary>

    @Query(
        """
        SELECT sf.storage_order AS storageId,
         s.name AS storageName,
          sf.code AS stockForecastCode,
          sf.id AS stockForecastId,
           p.name AS pharmaName,
            p.id AS pharmaId,
             sfd.quantity AS forecastQuantity,
              sfd.stock_amount AS stockQuantity
        FROM stock_forecasting sf
                 LEFT JOIN system.sys_storage s ON sf.storage_order = s.id AND s.is_active = true AND s.is_deleted = false
                 LEFT JOIN stock_forecasting_detail sfd ON sf.id = sfd.stock_forecasting_id
                 LEFT JOIN system.sys_pharma p ON p.id = :pharmaId
        WHERE sfd.pharma_id = :pharmaId
          AND sf.id IN (:forecastIds)
    """, nativeQuery = true
    )
    fun getDetailForecastByPharmaId(pharmaId: UUID, forecastIds: List<UUID>): List<StockForecastingSummaryDetail>
    fun findAllByDocRefAndIsDeleted(docRef: UUID, isDeleted: Boolean): MutableList<StockForecasting>


    fun findByIdInAndIsDeletedFalse(ids: MutableCollection<UUID>): List<StockForecasting>


    fun findByDocRefAndIdNotInAndIsDeletedFalse(docRef: UUID, id: MutableCollection<UUID>): List<StockForecasting>
}