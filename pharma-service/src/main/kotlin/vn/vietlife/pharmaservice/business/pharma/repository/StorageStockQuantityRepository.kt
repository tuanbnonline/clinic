package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchOrdered
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaStorageStockRemainProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantityProjectionDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity

interface StorageStockQuantityRepository : JpaRepository<StorageStockQuantity, Long> {

    @Query(
        """
        with sumQuantity as (select ssq.pharma_id, sum(ssq.quantity) as quantity
                     from storage_stock_quantity ssq
                     where (coalesce(:#{#search.storageId}, null) is null or :#{#search.storageId} = ssq.storage_id)
                     and (coalesce(:#{#search.pharmaId}, null) is null or :#{#search.pharmaId} = ssq.pharma_id)
                     group by ssq.pharma_id),
             sumBooking as (select ssb.pharma_id, sum(ssb.booking_value) as bookingQuantity
                            from storage_stock_booking_detail ssb
                            where (coalesce(:#{#search.storageId}, null) is null or :#{#search.storageId} = ssb.storage_id)
                            and (coalesce(:#{#search.pharmaId}, null) is null or :#{#search.pharmaId} = ssb.pharma_id)
                            group by ssb.pharma_id)
        select sq.pharma_id as pharmaId,
               coalesce(sq.quantity, 0) - coalesce(sb.bookingQuantity, 0) as remainQuantity,
               p.name as pharmaName,
               p.code as pharmaCode,
               p.active_pharma_ingredient as pharmaActiveIngredient,
               p.unit_use_id as pharmaUnitUseId,
               c.name   as pharmaUnitUseName
        from sumQuantity sq
                 left join sumBooking sb on sq.pharma_id = sb.pharma_id
                 left join system.sys_pharma p on sq.pharma_id = p.id and p.is_deleted = false and p.is_active = true
                 left join system.sys_category c on p.unit_use_id = c.id and c.is_deleted = false and c.is_active = true
        where (coalesce(:#{#search.name}, null) is null or lower(p.name) ilike concat('%', lower(:#{#search.name}), '%'))
    """, nativeQuery = true
    )
    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable,
    ): Page<StorageStockQuantityProjectionDTO>


    @Query(
        """
        select new vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO(ssq)
        from StorageStockQuantity ssq
        where (coalesce(:#{#search.storageId}, null) is null or ssq.storageId = :#{#search.storageId})
        and (coalesce(:#{#search.pharmaId}, null) is null or ssq.pharmaId = :#{#search.pharmaId})
    """
    )
    fun searchBatchesWithRemain(search: SearchBatchesWithRemainDTO, pageable: Pageable): Page<StorageStockQuantityDTO>
    fun findAllByPharmaIdAndStorageId(pharmaId: Long, storageId: Long, sort: Sort): MutableList<StorageStockQuantity>

    @Query(
        """
            with sumQuantity as (select ssq.pharma_id, sum(ssq.quantity) as quantity
                             from storage_stock_quantity ssq
                             where (:storageId is null or :storageId = ssq.storage_id)
                             group by ssq.pharma_id),
             sumBooking as (select ssb.pharma_id, sum(ssb.booking_value) as bookingQuantity
                            from storage_stock_booking_detail ssb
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
    fun checkPharmaRemain(pharmaIds: Array<Long>, storageId: Long?): List<PharmaStorageStockRemainProjection>
    fun findFirstByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: Long,
        storageId: Long,
        batchNumber: String,
    ): StorageStockQuantity?


    @Query(
        """
        select coalesce(sum(coalesce(ssq.quantity, 0)), 0)
        from StorageStockQuantity ssq
        where ssq.pharmaId = :pharmaId and ssq.storageId = :storageId
    """
    )
    fun getTotalQuantityByPharmaIdAndStorageId(pharmaId: Long, storageId: Long): Double

    @Query(
        """
        select coalesce(sum(ssq.quantity), 0)
            from storage_stock_quantity ssq
            where ssq.pharma_id = :pharmaId
              and ssq.storage_id = :storageId
              and ssq.batch_number = :batchNumber
    """, nativeQuery = true
    )
    fun getTotalQuantityByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: Long,
        storageId: Long,
        batchNumber: String,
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
}