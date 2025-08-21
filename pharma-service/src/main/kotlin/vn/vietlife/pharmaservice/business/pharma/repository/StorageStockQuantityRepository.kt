package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchOrdered
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockExpirationWarning.SearchStockExpirationWarning
import vn.vietlife.pharmaservice.business.pharma.dto.request.storageStockQuantity.SearchStorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.BatchStorageProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaStorageStockRemainProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTypeStorageProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockExpirationWarningProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantityProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantitySummary
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import java.util.*

interface StorageStockQuantityRepository : JpaRepository<StorageStockQuantity, UUID> {

    @Query(
        """
        with sumQuantity AS (SELECT ssq.pharma_id, sum(ssq.quantity) AS quantity
                     FROM hms.storage_stock_quantity ssq
                     WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR :#{#search.storageId} = ssq.storage_id)
                     AND (COALESCE(:#{#search.pharmaId}, NULL) IS NULL OR :#{#search.pharmaId} = ssq.pharma_id)
                     GROUP BY ssq.pharma_id),
             sumBooking AS (SELECT ssb.pharma_id, sum(ssb.booking_value) AS bookingQuantity
                            FROM hms.storage_stock_booking_detail ssb
                            WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR :#{#search.storageId} = ssb.storage_id)
                            AND (COALESCE(:#{#search.pharmaId}, NULL) IS NULL OR :#{#search.pharmaId} = ssb.pharma_id)
                            GROUP BY ssb.pharma_id)
        SELECT sq.pharma_id AS pharmaId,
               coalesce(sq.quantity, 0) - coalesce(sb.bookingQuantity, 0) AS remainQuantity,
               p.name AS pharmaName,
               p.code AS pharmaCode,
               p.active_pharma_ingredient AS pharmaActiveIngredient,
               p.unit_use_id AS pharmaUnitUseId,
               c.name   as pharmaUnitUseName
        FROM sumQuantity sq
                 LEFT JOIN sumBooking sb ON sq.pharma_id = sb.pharma_id
                 LEFT JOIN system.sys_pharma p ON sq.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
                 LEFT JOIN system.sys_category c ON p.unit_use_id = c.id AND c.is_deleted = false AND c.is_active = true
        WHERE (COALESCE(:#{#search.name}, NULL) IS NULL OR LOWER(UNACCENT(p.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.name}, '%')))
    """, nativeQuery = true
    )
    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable,
    ): Page<StorageStockQuantityProjection>


    @Query(
        """
        SELECT new vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO(ssq)
        FROM StorageStockQuantity ssq
        WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR ssq.storageId = :#{#search.storageId})
        AND (COALESCE(:#{#search.pharmaId}, NULL) IS NULL OR ssq.pharmaId = :#{#search.pharmaId})
    """
    )
    fun searchBatchesWithRemain(search: SearchBatchesWithRemainDTO, pageable: Pageable): Page<StorageStockQuantityDTO>
    fun findAllByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID, sort: Sort): MutableList<StorageStockQuantity>

    @Query(
        """
            with sumQuantity AS (SELECT ssq.pharma_id, sum(ssq.quantity) AS quantity
                             FROM hms.storage_stock_quantity ssq
                             WHERE (:storageId IS NULL OR :storageId = ssq.storage_id)
                             GROUP BY ssq.pharma_id),
             sumBooking AS (SELECT ssb.pharma_id, sum(ssb.booking_value) AS bookingQuantity
                            FROM hms.storage_stock_booking_detail ssb
                            WHERE (:storageId IS NULL OR :storageId = ssb.storage_id)
                            GROUP BY ssb.pharma_id)
            SELECT sq.pharma_id                                               as pharmaId,
                   coalesce(sq.quantity, 0) - coalesce(sb.bookingQuantity, 0) AS remainQuantity
            FROM sumQuantity sq
                     LEFT JOIN sumBooking sb ON sq.pharma_id = sb.pharma_id
                     LEFT JOIN system.sys_pharma p ON sq.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
            WHERE p.id = ANY(:pharmaIds)
        """, nativeQuery = true
    )
    fun checkPharmaRemain(pharmaIds: Array<UUID>, storageId: UUID?): List<PharmaStorageStockRemainProjection>
    fun findFirstByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockQuantity?


    @Query(
        """
        SELECT coalesce(sum(COALESCE(ssq.quantity, 0)), 0)
        FROM StorageStockQuantity ssq
        WHERE ssq.pharmaId = :pharmaId AND ssq.storageId = :storageId
    """
    )
    fun getTotalQuantityByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): Double

    @Query(
        """
        SELECT coalesce(sum(ssq.quantity), 0)
            FROM hms.storage_stock_quantity ssq
            WHERE ssq.pharma_id = :pharmaId
              AND ssq.storage_id = :storageId
              AND ssq.batch_number = :batchNumber
              AND (COALESCE(:batchNumber,null) IS NULL OR ssq.batch_number = :batchNumber)
    """, nativeQuery = true
    )
    fun getTotalQuantityByPharmaIdAndStorageIdAndBatchNumberAndDocRef(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
        docRef: UUID? = null,
    ): Double


    @Query(
        """
        SELECT ssq
        FROM StorageStockQuantity ssq
        WHERE ssq.pharmaId = :#{#search.pharmaId}
        AND ssq.storageId = :#{#search.storageId}
        AND ssq.quantity > 0
        ORDER BY ssq.expireDate asc, ssq.docDate asc
    """
    )
    fun getBatchesOrdered(search: SearchBatchOrdered): List<StorageStockQuantity>

    @Query(
        """
            SELECT p.id   AS pharmaId,
                   p.name AS pharmaName,
                   p.code AS pharmaCode,
                   SUM(ssq.quantity) AS remainQuantity
            FROM hms.storage_stock_quantity ssq
                     JOIN system.sys_pharma p ON ssq.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
                     JOIN system.sys_pharma_type ps ON p.pharma_type = ps.id AND ps.is_deleted = false AND p.is_active = true
            WHERE (p.code ILIKE :keyword OR p.name ILIKE :keyword)
              AND p.pharma_type = :pharmaType
              AND ssq.storage_id = :storageId
            GROUP BY p.id, p.name, p.code
    """, nativeQuery = true
    )
    fun findByPharmaTypeStorage(keyword: String, pharmaType: UUID, storageId: UUID): List<PharmaTypeStorageProjection>

    @Query(
        """
            WITH batch AS (SELECT ssq.id,
                                  ssq.pharma_id,
                                  ssq.storage_id,
                                  ssq.batch_number,
                                  ssq.expire_date,
                                  ssq.doc_date,
                                  ssq.price_cost,
                                  ssq.quantity
                           FROM hms.storage_stock_quantity ssq
                           WHERE ssq.pharma_id = :pharmaId
                             AND ssq.storage_id = :storageId),
                 ranked_batch AS (SELECT *,
                                         ROW_NUMBER() OVER (
                                             PARTITION BY batch_number
                                             ORDER BY expire_date , doc_date
                                             ) AS rn
                                  FROM batch)
            SELECT id           AS storageStockQuantityId,
                   batch_number AS batchNumber,
                   price_cost   AS priceCost,
                   expire_date  AS expireDate,
                   quantity     AS quantity
            FROM ranked_batch
            WHERE rn = 1
    """, nativeQuery = true
    )
    fun findBatchStorage(pharmaId: UUID, storageId: UUID): List<BatchStorageProjection>


    fun findFirstByStorageIdAndPharmaIdAndBatchNumberAndDocRef(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        docRef: UUID,
    ): StorageStockQuantity?

    @Query(
        """
        SELECT 
            ssq.pharma_id AS pharmaId,
            p.code AS pharmaCode,
            p.name AS pharmaName,
            unit.id AS unitId,
            unit.name AS unitName,
            p.active_pharma_ingredient AS activePharmaIngredient,
            coalesce(sum(ssq.quantity),0) AS quantity
        FROM hms.storage_stock_quantity ssq
            LEFT JOIN system.sys_pharma p ON ssq.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category unit ON unit.id = p.unit_storage_id AND unit.is_active = true AND unit.is_deleted = false
        WHERE (COALESCE(:#{#search.storageIds}, NULL) IS NULL OR ssq.storage_id IN (:#{#search.storageIds}))
        AND (COALESCE(:#{#search.pharmaCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaCode}, '%')))
        AND (COALESCE(:#{#search.pharmaName}, NULL) IS NULL OR LOWER(UNACCENT(p.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaName}, '%')))
        GROUP BY ssq.pharma_id,p.code,p.name,p.active_pharma_ingredient,unit.id
    """, nativeQuery = true
    )
    fun searchStockSummary(search: SearchStorageStockQuantity, pageable: Pageable): Page<StorageStockQuantitySummary>

    @Query(
        """
        SELECT 
            p.pharma_type AS pharmaType,
            spt.name AS pharmaTypeName,
            ssq.pharma_id AS pharmaId,
            p.code AS pharmaCode,
            p.name AS pharmaName,
            unit.id AS unitId,
            unit.name AS unitName,
            ssq.batch_number AS batchNumber,
            ssq.expire_date AS expireDate,
            ssq.quantity AS quantity,
            ssq.doc_ref AS docRef,
            psd.code AS docRefCode,
            date_part('days', ssq.expire_date - current_timestamp) AS remainDuration
        FROM hms.storage_stock_quantity ssq
            LEFT JOIN system.sys_pharma p ON ssq.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_pharma_type spt ON spt.id = p.pharma_type AND spt.is_active = true AND spt.is_deleted = false
            LEFT JOIN system.sys_category unit ON unit.id = p.unit_storage_id AND unit.is_active = true AND unit.is_deleted = false
            LEFT JOIN hms.pharma_stock_document psd ON ssq.doc_ref = psd.id AND psd.is_active = true AND psd.is_deleted = false
        WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR ssq.storage_id IN (:#{#search.storageId}))
        AND (COALESCE(:#{#search.pharmaCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaCode}, '%')))
        AND (COALESCE(:#{#search.pharmaType}, NULL) IS NULL OR p.pharma_type = :#{#search.pharmaType})
        AND (COALESCE(:#{#search.pharmaName}, NULL) IS NULL OR LOWER(UNACCENT(p.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaName}, '%')))
    """, nativeQuery = true
    )
    fun searchStockExpirationWarning(
        search: SearchStockExpirationWarning,
        pageable: Pageable,
    ): Page<StockExpirationWarningProjection>
}