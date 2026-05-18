package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.adminservice.business.category.dto.request.SearchStoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningProjection
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningStorageProjection
import vn.vietlife.adminservice.business.category.entity.StoragePeriodBeginning
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.util.*

interface StoragePeriodBeginningRepository : JpaRepository<StoragePeriodBeginning, UUID> {

    @Query(
        """
            SELECT DISTINCT
                sp.id as pharmaId,
                sp.code as pharmaCode,
                sp.name as pharmaName,
                ss.id as storageId,
                sp.unit_storage_id as unitId,
                sc.name as unitName,
                sc.code as unitCode,
                ssq.batch_number as batchNumber,
                ssq.doc_ref as docRef, 
                ssq.expire_date as expireDate,
                psd.date as docDate,
                psd.code as docCode,
                COALESCE(ssq.price_purchase, 0) AS pricePurchase,
                COALESCE(ssq.price_cost, 0) AS priceCost,
                COALESCE(ssq.price_sell, 0) AS priceSell,
                COALESCE(ssq.quantity, 0) AS quantity
            FROM system.sys_storage_pharma ssp
            LEFT JOIN system.sys_storage ss ON (ssp.storage_id = ss.id AND ss.is_active = true AND ss.is_deleted = false)
            LEFT JOIN system.sys_pharma sp ON (ssp.pharma_id = sp.id AND sp.is_active = true AND sp.is_deleted = false)
            LEFT JOIN system.sys_category sc ON (sp.unit_storage_id = sc.id AND sc.is_active = true AND sc.is_deleted = false)
            LEFT JOIN hms.storage_stock_quantity ssq ON (ssq.pharma_id = ssp.pharma_id and ssq.storage_id = ssp.storage_id)
            LEFT JOIN hms.pharma_stock_document psd ON (ssq.doc_ref = psd.id AND psd.is_active = true AND psd.is_deleted = false)
            WHERE (coalesce(:#{#searchParam.storageId},null) is null or ssp.storage_id = :#{#searchParam.storageId})
            AND (ssp.storage_id in (:#{#searchParam.storageIds}))
            ORDER BY sp.name ASC
        """,

        countQuery = """
           SELECT COUNT(*) FROM (
             SELECT DISTINCT
                sp.id as pharmaId,
                sp.code as pharmaCode,
                sp.name as pharmaName,
                ss.id as storageId,
                sp.unit_storage_id as unitId,
                sc.name as unitName,
                ssq.batch_number as batchNumber,
                ssq.doc_ref as docRef,
                ssq.expire_date as expireDate,
                psd.date as docDate,
                psd.code as docCode,
                COALESCE(ssq.price_purchase, 0) AS pricePurchase,
                COALESCE(ssq.price_cost, 0) AS priceCost,
                COALESCE(ssq.price_sell, 0) AS priceSell,
                COALESCE(ssq.quantity, 0) AS quantity
            FROM system.sys_storage_pharma ssp
            LEFT JOIN system.sys_storage ss ON (ssp.storage_id = ss.id AND ss.is_active = true AND ss.is_deleted = false)
            LEFT JOIN system.sys_pharma sp ON (ssp.pharma_id = sp.id AND sp.is_active = true AND sp.is_deleted = false)
            LEFT JOIN system.sys_category sc ON (sp.unit_storage_id = sc.id AND sc.is_active = true AND sc.is_deleted = false)
            LEFT JOIN hms.storage_stock_quantity ssq ON (ssq.pharma_id = ssp.pharma_id and ssq.storage_id = ssp.storage_id)
            LEFT JOIN hms.pharma_stock_document psd ON (ssq.doc_ref = psd.id AND psd.is_active = true AND psd.is_deleted = false)
            WHERE (coalesce(:#{#searchParam.storageId},null) is null or ssp.storage_id = :#{#searchParam.storageId})
            AND (ssp.storage_id in (:#{#searchParam.storageIds}))
            ) x
        """,
        nativeQuery = true
    )
    fun search(
        searchParam: SearchStoragePeriodBeginningRequestDTO,
        pageable: Pageable
    ): Page<StoragePeriodBeginningProjection>

    @Query(
        value = """
        SELECT MAX(CAST(SUBSTRING(ssp.value FROM 'K([0-9]+)$') AS INTEGER))
        FROM system.sys_stock_period ssp
        WHERE ssp.value LIKE :year || 'K%'
        AND (ssp.is_deleted IS NULL OR ssp.is_deleted = FALSE)
    """,
        nativeQuery = true
    )
    fun findLastNumberOfOtherValue(year: Int): Int?

    @Query(
        value = """
        SELECT COUNT(*) > 0
        FROM system.sys_stock_period ssp
        WHERE ssp.value = :value
          AND (ssp.is_deleted IS NULL OR ssp.is_deleted = FALSE)
    """,
        nativeQuery = true
    )
    fun existsByValue(value: String): Boolean

    @Query(
        value = """
        SELECT COUNT(*) > 0
        FROM system.sys_stock_period ssp
        WHERE ssp.value = :value
          AND (ssp.is_deleted IS NULL OR ssp.is_deleted = FALSE)
          AND (:id IS NULL OR ssp.id <> :id)
    """,
        nativeQuery = true
    )
    fun existsByValueAndNotId(value: String, id: UUID?): Boolean

    @Query(
        """
    SELECT *
    FROM system.sys_storage_period_beginning s
    WHERE 
      (:storageIds IS NULL 
          OR s.storage_id IN (:storageIds) 
          OR (s.storage_id IS NULL AND :allowNullStorageId = true))
      
      AND (:pharmaCodes IS NULL 
          OR s.pharma_id IN (:pharmaCodes) 
          OR (s.pharma_id IS NULL AND :allowNullPharmaId = true))
      
      AND (:docRefs IS NULL 
          OR s.doc_ref IN (:docRefs) 
          OR (s.doc_ref IS NULL AND :allowNullDocRef = true))
      
      AND (:batchNumbers IS NULL 
          OR s.batch_number IN (:batchNumbers) 
          OR (s.batch_number IS NULL AND :allowNullBatch = true))
      
      AND (:stockPeriodIds IS NULL 
          OR s.storage_period_id IN (:stockPeriodIds) 
          OR (s.storage_period_id IS NULL AND :allowNullStockPeriod = true))
    """,
        nativeQuery = true
    )
    fun getStoragePeriodBeginningList(
        @Param("storageIds") storageIds: Collection<UUID>?,
        @Param("pharmaCodes") pharmaCodes: Collection<String>?,
        @Param("docCodes") docCodes: Collection<String>?,
        @Param("batchNumbers") batchNumbers: Collection<String>?,
        @Param("stockPeriodIds") stockPeriodIds: Collection<UUID>?,

        @Param("allowNullStorageId") allowNullStorageId: Boolean = true,
        @Param("allowNullPharmaId") allowNullPharmaId: Boolean = true,
        @Param("allowNullDocRef") allowNullDocRef: Boolean = true,
        @Param("allowNullBatch") allowNullBatch: Boolean = true,
        @Param("allowNullStockPeriod") allowNullStockPeriod: Boolean = true,
    ): List<StoragePeriodBeginning>


    @Query(
        """
        SELECT 
            sspb.storage_id as storageId,
            sspb.storage_period_id as storagePeriodId,
            ssp.value AS value,
            ssp.start_date as startDate,
            ssp.end_date as endDate
        FROM system.sys_storage_period_beginning sspb
        LEFT JOIN system.sys_stock_period ssp on sspb.storage_period_id = ssp.id
        LEFT JOIN system.sys_storage ss on sspb.storage_id = ss.id
        WHERE (ssp.is_deleted IS NULL OR ssp.is_deleted = false)
        AND sspb.storage_id = :storageId
        AND ss.is_active = true
        ORDER BY ssp.start_date ASC
    """,
        nativeQuery = true
    )
    fun getByStorageId(storageId: UUID?): List<StoragePeriodBeginningStorageProjection>

    fun existsStoragePeriodBeginningByStorageId(storageId: UUID): Boolean

    @Query(
        """
        select exists(
            select 1 from hms.pharma_stock_document psd
            where (psd.storage_in_id = :storageId
            or psd.storage_out_id = :storageId)
            and psd.is_deleted = false
            and psd.is_active = true
            and psd.status = cast(:#{#stockDocumentStatus.name()} as hms.stock_document_status)
        )
    """, nativeQuery = true
    )
    fun existsStockDocumentByStorageId(
        storageId: UUID,
        stockDocumentStatus: StockDocumentStatus = StockDocumentStatus.DRAFT
    ): Boolean


}