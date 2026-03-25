package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchOrdered
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockexpirationwarning.SearchStockExpirationWarning
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.GetAllByStorageAndPharmaIdsRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.SearchStorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.dto.response.RemainProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.*
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import java.util.*

interface StorageStockQuantityRepository : JpaRepository<StorageStockQuantity, UUID> {

    @Query(
        """
        with sumQuantity as (select ssq.pharma_id as pharmaId, sum(ssq.quantity) as quantity
                     from hms.storage_stock_quantity ssq
                     where (coalesce(:#{#search.storageId}, null) is null or :#{#search.storageId} = ssq.storage_id)
                     and (coalesce(:#{#search.pharmaId}, null) is null or :#{#search.pharmaId} = ssq.pharma_id)
                     group by ssq.pharma_id),
             sumBooking as (select ssb.pharma_id as pharmaId, sum(ssb.booking_value) as bookingQuantity
                            from hms.storage_stock_booking ssb
                            where (coalesce(:#{#search.storageId}, null) is null or :#{#search.storageId} = ssb.storage_id)
                            and (coalesce(:#{#search.pharmaId}, null) is null or :#{#search.pharmaId} = ssb.pharma_id)
                            group by ssb.pharma_id)
        select sq.pharmaId as pharmaId,
               coalesce(sq.quantity, 0) - coalesce(sb.bookingQuantity, 0) as remainQuantity,
               p.name as pharmaName,
               p.code as pharmaCode,
               p.active_pharma_ingredient as activePharmaIngredient,
               p.packaging as packaging,
               p.unit_use_id as pharmaUnitUseId,
               unit.name   as pharmaUnitUseName,
               p.route_id   as pharmaRouteId,
                p.pharma_group as pharmaGroup
        from sumQuantity sq
                 left join sumBooking sb on sq.pharmaId = sb.pharmaId
                 left join system.sys_pharma p on sq.pharmaId = p.id and p.is_deleted = false and p.is_active = true
                 left join system.sys_category unit on p.unit_use_id = unit.id and unit.is_deleted = false and unit.is_active = true
        where (coalesce(:#{#search.name}, null) is null 
                or lower(p.name) ilike concat('%', lower(:#{#search.name}), '%')
                or lower(p.code) ilike concat('%', lower(:#{#search.name}), '%')
                or lower(p.strength) ilike concat('%', lower(:#{#search.name}), '%')
                or lower(p.active_pharma_ingredient) ilike concat('%', lower(:#{#search.name}), '%')
        )

    """,
        countQuery = """
        with sumQuantity as (select ssq.pharma_id as pharmaId
                     from hms.storage_stock_quantity ssq
                     where (coalesce(:#{#search.storageId}, null) is null or :#{#search.storageId} = ssq.storage_id)
                     and (coalesce(:#{#search.pharmaId}, null) is null or :#{#search.pharmaId} = ssq.pharma_id)
                     group by ssq.pharma_id),
             sumBooking as (select ssb.pharma_id as pharmaId
                            from hms.storage_stock_booking ssb
                            where (coalesce(:#{#search.storageId}, null) is null or :#{#search.storageId} = ssb.storage_id)
                            and (coalesce(:#{#search.pharmaId}, null) is null or :#{#search.pharmaId} = ssb.pharma_id)
                            group by ssb.pharma_id)
        select count(1)
        from sumQuantity sq
                 left join sumBooking sb on sq.pharmaId = sb.pharmaId
                 left join system.sys_pharma p on sq.pharmaId = p.id and p.is_deleted = false and p.is_active = true
                 left join system.sys_category c on p.unit_use_id = c.id and c.is_deleted = false and c.is_active = true
        where (coalesce(:#{#search.name}, null) is null 
                    or lower(p.name) ilike concat('%', lower(:#{#search.name}), '%')
                    or lower(p.code) ilike concat('%', lower(:#{#search.name}), '%')
                    or lower(p.strength) ilike concat('%', lower(:#{#search.name}), '%')
                    or lower(p.active_pharma_ingredient) ilike concat('%', lower(:#{#search.name}), '%')
        )
    """, nativeQuery = true
    )
    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable,
    ): Page<StorageStockQuantityProjection>


    @Query(
        """
        select new vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO(ssq,sd)
        from StorageStockQuantity ssq
            left join StockDocument sd on ssq.docRef = sd.id and sd.isActive = true and sd.isDeleted = false
        where (coalesce(:#{#search.storageId}, null) is null or ssq.storageId = :#{#search.storageId})
        and (coalesce(:#{#search.pharmaId}, null) is null or ssq.pharmaId = :#{#search.pharmaId})
    """
    )
    fun searchBatchesWithRemain(search: SearchBatchesWithRemainDTO, pageable: Pageable): Page<StorageStockQuantityDTO>
    fun findAllByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID, sort: Sort): MutableList<StorageStockQuantity>

    @Query(
        """
            with sumQuantity as (select ssq.pharma_id, sum(ssq.quantity) as quantity
                             from hms.storage_stock_quantity ssq
                             where (:storageId is null or :storageId = ssq.storage_id)
                             group by ssq.pharma_id),
             sumBooking as (select ssb.pharma_id, sum(ssb.booking_value) as bookingQuantity
                            from hms.storage_stock_booking_detail ssb
                            where (:storageId is null or :storageId = ssb.storage_id)
                            group by ssb.pharma_id)
            select sq.pharma_id                                               as pharmaId,
                   coalesce(sq.quantity, 0) - coalesce(sb.bookingQuantity, 0) as remainQuantity
            from sumQuantity sq
                     left join sumBooking sb on sq.pharma_id = sb.pharma_id
                     left join system.sys_pharma p on sq.pharma_id = p.id and p.is_deleted = false and p.is_active = true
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
        select coalesce(sum(coalesce(ssq.quantity, 0)), 0)
        from StorageStockQuantity ssq
        where ssq.pharmaId = :pharmaId and ssq.storageId = :storageId
    """
    )
    fun getTotalQuantityByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): Double

    @Query(
        """
        select coalesce(sum(ssq.quantity), 0)
            from hms.storage_stock_quantity ssq
            where ssq.pharma_id = :pharmaId
              and ssq.storage_id = :storageId
              and ssq.batch_number = :batchNumber
              and (coalesce(:docRef,null) is null or ssq.doc_ref = :docRef)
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
        select ssq
        from StorageStockQuantity ssq
        where ssq.pharmaId = :#{#search.pharmaId}
        and ssq.storageId = :#{#search.storageId}
        and ssq.quantity > 0
        order by ssq.expireDate asc, ssq.docDate asc
    """
    )
    fun getBatchesOrdered(search: SearchBatchOrdered): List<StorageStockQuantity>

    @Query(
        """
            SELECT p.id   AS pharmaId,
                   p.name AS pharmaName,
                   p.code AS pharmaCode,
                   SUM(ssq.quantity) AS remainQuantity,
                   p.unit_use_id AS unitId
            FROM hms.storage_stock_quantity ssq
                     JOIN system.sys_pharma p ON ssq.pharma_id = p.id AND p.is_deleted = false AND p.is_active = true
                     JOIN system.sys_pharma_type ps ON p.pharma_type = ps.id AND ps.is_deleted = false AND p.is_active = true
            WHERE (p.code ilike :keyword OR p.name ilike :keyword)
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
                                  ssq.price_sell,
                                  ssq.price_purchase,
                                  ssq.quantity,
                                  ssq.doc_ref
                           FROM hms.storage_stock_quantity ssq
                           WHERE ssq.pharma_id = :pharmaId
                             AND ssq.storage_id = :storageId),
                 ranked_batch AS (SELECT *,
                                         ROW_NUMBER() OVER (
                                             PARTITION BY batch_number
                                             ORDER BY expire_date, doc_date
                                             ) AS rn
                                  FROM batch)
            SELECT id               AS storageStockQuantityId,
                   batch_number     AS batchNumber,
                   price_cost       AS priceCost,
                   price_sell       AS priceSell,
                   price_purchase   AS pricePurchase,
                   expire_date      AS expireDate,
                   quantity         AS quantity,
                   doc_ref          AS docRef,
                   doc_date         AS docDate
            FROM ranked_batch
            WHERE rn = 1
            ORDER BY expireDate, doc_date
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
        select 
            ssq.pharma_id as pharmaId,
            p.code as pharmaCode,
            p.name as pharmaName,
            unit.id as unitId,
            unit.name as unitName,
            p.active_pharma_ingredient as activePharmaIngredient,
            coalesce(sum(ssq.quantity),0) as quantity
        from hms.storage_stock_quantity ssq
            left join system.sys_pharma p on ssq.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
        where (coalesce(:#{#search.storageIds},null) is null or ssq.storage_id in (:#{#search.storageIds}))
        and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
        and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
        and (coalesce(:#{#search.keyword},null) is null or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%') 
         or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%')
         )
        group by ssq.pharma_id,p.code,p.name,p.active_pharma_ingredient,unit.id
    """, nativeQuery = true
    )
    fun searchStockSummary(search: SearchStorageStockQuantity, pageable: Pageable): Page<StorageStockQuantitySummary>


    @Query(
        """
        select 
            ssq.pharma_id as pharmaId,
            p.code as pharmaCode,
            p.name as pharmaName,
            unit.id as unitId,
            unit.name as unitName,
            p.active_pharma_ingredient as activePharmaIngredient,
            coalesce(sum(ssq.quantity),0) as quantity
        from hms.storage_stock_quantity ssq
            left join system.sys_pharma p on ssq.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
        where (coalesce(:#{#search.storageIds},null) is null or ssq.storage_id in (:#{#search.storageIds}))
        and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
        and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
        group by ssq.pharma_id,p.code,p.name,p.active_pharma_ingredient,unit.id
    """, nativeQuery = true
    )
    fun searchStockSummaryDetail(
        search: SearchStorageStockQuantity,
        pageable: Pageable,
    ): Page<StorageStockQuantitySummary>

    @Query(
        """
        select 
            p.pharma_type as pharmaType,
            spt.name as pharmaTypeName,
            ssq.pharma_id as pharmaId,
            p.code as pharmaCode,
            p.name as pharmaName,
            unit.id as unitId,
            unit.name as unitName,
            ssq.batch_number as batchNumber,
            ssq.expire_date as expireDate,
            ssq.quantity as quantity,
            ssq.doc_ref as docRef,
            psd.code as docRefCode,
            date_part('days', ssq.expire_date - current_timestamp) as remainDuration
        from hms.storage_stock_quantity ssq
            left join system.sys_pharma p on ssq.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_pharma_type spt on spt.id = p.pharma_type and spt.is_active = true and spt.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            left join hms.pharma_stock_document psd on ssq.doc_ref = psd.id and psd.is_active = true and psd.is_deleted = false
        where (coalesce(:#{#search.storageId},null) is null or ssq.storage_id in (:#{#search.storageId}))
        and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
        and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
        and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
    """, nativeQuery = true
    )
    fun searchStockExpirationWarning(
        search: SearchStockExpirationWarning,
        pageable: Pageable,
    ): Page<StockExpirationWarningProjection>

    @Query(
        """
            SELECT *
            FROM hms.storage_stock_quantity s
            WHERE 
              (:storageIds IS NULL 
                  OR s.storage_id IN (:storageIds) 
                  OR (s.storage_id IS NULL AND :allowNullStorageId = true))
              
              AND (:pharmaIds IS NULL 
                  OR s.pharma_id IN (:pharmaIds) 
                  OR (s.pharma_id IS NULL AND :allowNullPharmaId = true))
              
              AND (:docRefs IS NULL 
                  OR s.doc_ref IN (:docRefs) 
                  OR (s.doc_ref IS NULL AND :allowNullDocRef = true))
              
              AND (:batchNumbers IS NULL 
                  OR s.batch_number IN (:batchNumbers) 
                  OR (s.batch_number IS NULL AND :allowNullBatch = true))
    """,
        nativeQuery = true
    )
    fun getStorageStockQuantityList(
        @Param("storageIds") storageIds: List<UUID>?,
        @Param("pharmaIds") pharmaIds: List<UUID>?,
        @Param("docRefs") docRefs: List<UUID>?,
        @Param("batchNumbers") batchNumbers: List<String>?,

        @Param("allowNullStorageId") allowNullStorageId: Boolean = true,
        @Param("allowNullPharmaId") allowNullPharmaId: Boolean = true,
        @Param("allowNullDocRef") allowNullDocRef: Boolean = true,
        @Param("allowNullBatch") allowNullBatch: Boolean = true,
    ): List<StorageStockQuantity>

    @Query(
        """
            with sumQuantity as (select ssq.pharma_id as pharmaId,sum(ssq.quantity) as quantity
                     from hms.storage_stock_quantity ssq
                     where (coalesce(:#{#storageId}, null) is null or :#{#storageId} = ssq.storage_id)
                     group by ssq.pharma_id),
            sumBooking as (select ssb.pharma_id as pharmaId,sum(ssb.booking_value) as bookingQuantity
                            from hms.storage_stock_booking ssb
                            where (coalesce(:#{#storageId}, null) is null or :#{#storageId} = ssb.storage_id)
                            group by ssb.pharma_id)
            
            SELECT pharma.* FROM (
                 SELECT p.id AS pharmaId,
                        p.code AS pharmaCode,
                        p.name AS pharmaName,
                        p.pharma_class AS pharmaClass,
                        pc.name AS pharmaClassName,
                        p.route_id AS routeId,
                        p.unit_use_id AS unitUseId,
                        p.active_pharma_ingredient AS activePharmaIngredient,
                        p.strength AS strength,
                        p.packaging AS packaging,
                        (COALESCE(q.quantity, 0) - COALESCE(b.bookingQuantity, 0)) AS remainQuantity 
                    FROM system.sys_pharma p
                        LEFT JOIN sumQuantity q on q.pharmaId = p.id
                        LEFT JOIN sumBooking b on b.pharmaId = p.id
                        LEFT JOIN system.sys_pharma_class pc ON p.pharma_class = pc.id AND pc.is_active = true AND pc.is_deleted = false
                WHERE (unaccent(p.code) ilike unaccent(:keyword) OR unaccent(p.name) ilike unaccent(:keyword))
            ) pharma
            WHERE :remain = FALSE OR pharma.remainQuantity > 0
    """, countQuery = """
        WITH sumQuantity AS (
            SELECT
                ssq.pharma_id AS pharmaId,
                SUM(ssq.quantity) AS quantity
            FROM hms.storage_stock_quantity ssq
            WHERE (COALESCE(:#{#storageId}, NULL) IS NULL OR :#{#storageId} = ssq.storage_id)
            GROUP BY ssq.pharma_id
        ),
        sumBooking AS (
            SELECT
                ssb.pharma_id AS pharmaId,
                SUM(ssb.booking_value) AS bookingQuantity
            FROM hms.storage_stock_booking ssb
            WHERE (COALESCE(:#{#storageId}, NULL) IS NULL OR :#{#storageId} = ssb.storage_id)
            GROUP BY ssb.pharma_id
        )
        SELECT COUNT(1) 
        FROM (
            SELECT
                p.id,
                (COALESCE(q.quantity, 0) - COALESCE(b.bookingQuantity, 0)) AS remainQuantity
            FROM system.sys_pharma p
                LEFT JOIN sumQuantity q ON q.pharmaId = p.id
                LEFT JOIN sumBooking b ON b.pharmaId = p.id
                LEFT JOIN system.sys_pharma_class pc 
                    ON p.pharma_class = pc.id
                    AND pc.is_active = TRUE
                    AND pc.is_deleted = FALSE
            WHERE (unaccent(p.code) ILIKE unaccent(:keyword)
                OR unaccent(p.name) ILIKE unaccent(:keyword))
        ) pharma
        WHERE :remain = FALSE OR pharma.remainQuantity > 0
    """,

        nativeQuery = true
    )
    fun findPharmaRemainStorage(
        keyword: String,
        storageId: UUID,
        remain: Boolean
    ): List<PharmaStorageStockRemainProjection>


    @Query(
        """
        select ssq
        from StorageStockQuantity ssq
        where ssq.storageId = :#{#request.storageId}
        and ssq.pharmaId in :#{#request.pharmaIds}
        and ssq.quantity > 0 
    """
    )
    fun getAllByStorageIdAndPharmaIds(request: GetAllByStorageAndPharmaIdsRequest): List<StorageStockQuantity>

    @Query(
        """
       select coalesce(sum(coalesce(ssq.quantity,0)),0)
        from StorageStockQuantity ssq
        where ssq.pharmaId = :pharmaId
        and ssq.storageId = :storageId
        and ssq.batchNumber = :batchNumber
    """
    )
    fun getStockRemainByPharmaIdAndStorageIdAndBatchNumber(pharmaId: UUID, storageId: UUID, batchNumber: String): Double

    @Query(
        """
       select coalesce(sum(coalesce(ssq.quantity,0)),0)
        from StorageStockQuantity ssq
        where ssq.pharmaId = :pharmaId
        and ssq.storageId = :storageId
    """
    )
    fun getStockRemainByPharmaIdAndStorageId(pharmaId: UUID, storageId: UUID): Double

    @Query(
        value = """
        SELECT 
            COALESCE((
                SELECT SUM(COALESCE(ssq.quantity, 0))
                FROM hms.storage_stock_quantity ssq
                WHERE ssq.pharma_id = :pharmaId
                  AND ssq.storage_id = :storageId
                  AND ssq.batch_number = :batchNumber
            ), 0)
            -
            COALESCE((
                SELECT SUM(COALESCE(ssb.booking_value, 0))
                FROM hms.storage_stock_booking ssb
                WHERE ssb.pharma_id = :pharmaId
                  AND ssb.storage_id = :storageId
                  AND ssb.batch_number = :batchNumber
            ), 0)
        """,
        nativeQuery = true
    )
    fun getStorageQuantityMinusBookingByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): Double

    @Query(
        value = """
        SELECT 
            COALESCE((
                SELECT SUM(COALESCE(ssq.quantity, 0))
                FROM hms.storage_stock_quantity ssq
                WHERE ssq.pharma_id = :pharmaId
                  AND ssq.storage_id = :storageId
            ), 0)
            -
            COALESCE((
                SELECT SUM(COALESCE(ssb.booking_value, 0))
                FROM hms.storage_stock_booking ssb
                WHERE ssb.pharma_id = :pharmaId
                  AND ssb.storage_id = :storageId
            ), 0)
        """,
        nativeQuery = true
    )
    fun getStorageQuantityMinusBookingByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
    ): Double

    @Query(
        value = """
        SELECT
            p.pharma_id AS pharmaId,
            COALESCE(stock.total_quantity, 0) - COALESCE(booking.total_booking, 0) AS remain
        FROM (
            SELECT UNNEST(:pharmaIds) AS pharma_id
        ) p
        LEFT JOIN (
            SELECT
                ssq.pharma_id,
                SUM(COALESCE(ssq.quantity, 0)) AS total_quantity
            FROM hms.storage_stock_quantity ssq
            WHERE ssq.storage_id = :storageId
            GROUP BY ssq.pharma_id
        ) stock ON stock.pharma_id = p.pharma_id
        LEFT JOIN (
            SELECT
                ssb.pharma_id,
                SUM(COALESCE(ssb.booking_value, 0)) AS total_booking
            FROM hms.storage_stock_booking ssb
            WHERE ssb.storage_id = :storageId
            GROUP BY ssb.pharma_id
        ) booking ON booking.pharma_id = p.pharma_id
    """,
        nativeQuery = true
    )
    fun getRemainByPharmaIdsRaw(
        pharmaIds: List<UUID>,
        storageId: UUID
    ): List<RemainProjection>

    fun findByPharmaIdAndStorageIdAndDocRefAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        docRef: UUID,
        batchNumber: String,
    ): StorageStockQuantity?

}