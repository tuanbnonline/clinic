package vn.vietlife.pharmaservice.business.inventorycheck.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.SearchInventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.AdjustDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckProjection
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheck
import java.util.*

interface InventoryCheckRepository : JpaRepository<InventoryCheck, UUID> {
    @Query(
        """
        select ic.id as id, 
                ic.code as code, 
                ic.storage_id as storageId, 
                s.name as storageName, 
                ic.planned_date as plannedDate, 
                ic.actual_date as actualDate, 
                ic.purpose as purpose, 
                ic.conclusion as conclusion, 
                ic.is_processed as isProcessed, 
                ic.status as status,
                case
                   when decrease > 0 and increase > 0 then 'both'
                   when decrease > 0 then 'decrease'
                   when increase > 0 then 'increase'
                   else null
               end as adjustType
        from hms.inventory_check ic
            left join system.sys_storage s on ic.storage_id = s.id and s.is_deleted = false
            left join (
                    select inventory_check_id,
                           sum(case when actual_quantity > book_quantity then 1 else 0 end) as increase,
                           sum(case when actual_quantity < book_quantity then 1 else 0 end) as decrease
                    from hms.inventory_check_detail
                    where is_deleted = false and is_processed = false
                    group by inventory_check_id
                ) d on d.inventory_check_id = ic.id
        where ic.is_deleted = false
        and (coalesce(:#{#search.storageId},null) is null or ic.storage_id = :#{#search.storageId})
        and ( ic.storage_id in (:#{#search.storageIds}))
        and (coalesce(:#{#search.code},null) is null or ic.code ilike concat('%',lower(:#{#search.code}),'%'))
        and (coalesce(:#{#search.actualDateFrom},null) is null or ic.actual_date >= :#{#search.actualDateFrom})
        and (coalesce(:#{#search.actualDateTo},null) is null or ic.actual_date <= :#{#search.actualDateTo})
        and (coalesce(:#{#search.plannedDateFrom},null) is null or ic.planned_date >= :#{#search.plannedDateFrom})
        and (coalesce(:#{#search.plannedDateTo},null) is null or ic.planned_date <= :#{#search.plannedDateTo})
        and (coalesce(:#{#search.status},null) is null or ic.status = cast(:#{#search.status?.name} as hms.inventory_check_status))
    """,
        countQuery = """
        select count(1)
        from hms.inventory_check ic
        where ic.is_deleted = false
        and (coalesce(:#{#search.storageId},null) is null or ic.storage_id = :#{#search.storageId})
        and ( ic.storage_id in (:#{#search.storageIds}))
        and (coalesce(:#{#search.code},null) is null or ic.code ilike concat('%',lower(:#{#search.code}),'%'))
        and (coalesce(:#{#search.actualDateFrom},null) is null or ic.actual_date >= :#{#search.actualDateFrom})
        and (coalesce(:#{#search.actualDateTo},null) is null or ic.actual_date <= :#{#search.actualDateTo})
        and (coalesce(:#{#search.plannedDateFrom},null) is null or ic.planned_date >= :#{#search.plannedDateFrom})
        and (coalesce(:#{#search.plannedDateTo},null) is null or ic.planned_date <= :#{#search.plannedDateTo})
        and (coalesce(:#{#search.status},null) is null or ic.status = cast(:#{#search.status?.name} as hms.inventory_check_status))
        """,
        nativeQuery = true
    )
    fun search(search: SearchInventoryCheckRequest, pageable: Pageable): Page<InventoryCheckProjection>

    @Query(
        """
                select p.name as pharmaName,
                p.id as pharmaId,
                p.code as pharmaCode,
                unit.name as unitName,
                unit.id as unitId,
                
                stock.storage_id as storageId,
                stock.quantity as bookQuantity,
                stock.batch_number as batchNumber,
                stock.doc_ref as docRef,
                stock.expire_date as expireDate,
                stock.doc_date as docDate,
                stock.price_sell as priceSell,
                stock.price_cost as priceCost,
                stock.price_purchase as pricePurchase,
                stock.quantity as quantity
                
        from hms.inventory_check ic
            right join system.sys_storage_pharma sp on sp.storage_id = ic.storage_id
            left join system.sys_pharma p on p.id = sp.pharma_id and p.is_deleted = false
            left join hms.storage_stock_quantity stock on sp.pharma_id = stock.pharma_id and stock.storage_id = ic.storage_id 
            left join system.sys_category unit on p.unit_storage_id = unit.id and unit.is_deleted = false 
        where ic.id = :id
        and stock.batch_number is not null
    """, nativeQuery = true
    )
    fun getDetailByInventoryCheckId(id: UUID): List<InventoryCheckDetailProjection>

    @Query(
        """
        select  d.pharma_id as pharmaId,
                p.name as pharmaName,
                p.code as pharmaCode,
                unit.name as unitName,
                d.batch_number as batchNumber,
                d.storage_id as storageId,
                d.expire_date as expireDate,
                d.doc_ref as docRef,
                d.doc_date as docDate,
                d.price_sell as priceSell,
                d.price_cost as priceCost,
                d.price_purchase as pricePurchase,
                abs(d.difference_quantity) as quantity
        from hms.inventory_check_detail d 
            left join system.sys_pharma p on d.pharma_id = p.id and p.is_deleted = false
            left join system.sys_category unit on d.unit_id = unit.id and p.is_deleted = false
        where d.inventory_check_id = :id and d.is_deleted = false and d.is_processed = false
        and d.actual_quantity < d.book_quantity
    """, nativeQuery = true
    )
    ///Thực tế nhỏ hơn sổ sách thì phải làm kiểm kê giảm
    fun detailDecrease(id: UUID): List<AdjustDetailProjection>

    @Query(
        """
        select d.pharma_id as pharmaId,
                p.name as pharmaName,
                p.code as pharmaCode,
                unit.name as unitName,
                d.unit_id as unitId,
                d.batch_number as batchNumber,
                d.storage_id as storageId,
                d.expire_date as expireDate,
                d.doc_ref as docRef,
                d.doc_date as docDate,
                d.price_sell as priceSell,
                d.price_cost as priceCost,
                d.price_purchase as pricePurchase,
                abs(d.difference_quantity) as quantity
        from hms.inventory_check_detail d 
            left join system.sys_pharma p on d.pharma_id = p.id and p.is_deleted = false
            left join system.sys_category unit on d.unit_id = unit.id and p.is_deleted = false
        where d.inventory_check_id = :id and d.is_deleted = false and d.is_processed = false
        and d.actual_quantity > d.book_quantity
    """, nativeQuery = true
    )
    ///Thực tế lớn hơn sổ sách thì phải làm kiểm kê tăng
    fun detailIncrease(id: UUID): List<AdjustDetailProjection>
}