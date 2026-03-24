package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.pharmaservice.business.pharma.dto.request.reportstoragestock.SearchReportStorageStock
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockcard.SearchStockCard
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockiodetail.SearchStockIODetail
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockiosummary.SearchStockIOSummary
import vn.vietlife.pharmaservice.business.pharma.dto.response.reportstoragestock.ReportStorageStockDetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.reportstoragestock.ReportStorageStockSummaryProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockcard.StockCardProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockiodetail.StockIODetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockiosummary.StockIOSummaryProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog

interface PharmaTransactionLogRepository : JpaRepository<PharmaTransactionLog, String> {
    @Query(
        """
        with firstLastCte as (select l2.storage_id,
                             l2.batch_number,
                             l2.pharma_id,
                             first_value(l2.quantity_before)
                                over (partition by l2.pharma_id order by l2.last_updated_at )            as startQuantity,
                             last_value(l2.quantity_after) 
                                over (partition by l2.pharma_id order by l2.last_updated_at)             as endQuantity
                      from hms.pharma_transaction_log l2
                          left join system.sys_pharma p on l2.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                          left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                      where (coalesce(:#{#search.storageId},null) is null or l2.storage_id in (:#{#search.storageId}))
                        and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
                        and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
                        and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
                        and (coalesce(:#{#search.fromDate},null) is null or l2.last_updated_at >= :#{#search.fromDate} )
                        and (coalesce(:#{#search.toDate},null) is null or l2.last_updated_at <= :#{#search.toDate} )
                      ),
         sum as (select c.storage_id, c.batch_number, c.pharma_id, sum(c.startQuantity) as startQuantity,
                    sum(c.endQuantity) as endQuantity
                 from firstLastCte c
                 group by c.storage_id, c.batch_number, c.pharma_id)
            
        select 
            l.pharma_id as pharmaId,
            p.code as pharmaCode,
            p.name as pharmaName,
            unit.id as unitId,
            unit.name as unitName,
            sum.startQuantity as startQuantity,
            sum.endQuantity as endQuantity,
            (select sum(case when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then l.quantity_transaction
                              else 0 
                       end) ) as totalIn,
            (select sum(case when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then l.quantity_transaction
                              else 0 
                       end)) as totalOut
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            left join sum on l.storage_id = sum.storage_id and l.batch_number = sum.batch_number and
                          l.pharma_id = sum.pharma_id
        where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
        and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
        and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
        and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
        and (coalesce(:#{#search.fromDate},null) is null or l.last_updated_at >= :#{#search.fromDate} )
        and (coalesce(:#{#search.toDate},null) is null or l.last_updated_at <= :#{#search.toDate} )
        group by l.pharma_id,p.code, l.pharma_id, p.name, unit.id, unit.name,sum.startQuantity,sum.endQuantity
        """,
        countQuery = """
        select count(1)
        from (
            select 1 
            from hms.pharma_transaction_log l
                left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
            and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
            and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
            and (coalesce(:#{#search.fromDate},null) is null or l.last_updated_at >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.last_updated_at <= :#{#search.toDate} )
            group by l.pharma_id,p.code, l.pharma_id, p.name, unit.id, unit.name
        ) ctb
        """,
        nativeQuery = true
    )
    fun searchStockIOSummary(
        search: SearchStockIOSummary,
        pageable: Pageable,
        logTypeReceipt: String = PharmaTransactionLogType.RECEIPT.name,
        logTypeIssue: String = PharmaTransactionLogType.ISSUE.name,
    ): Page<StockIOSummaryProjection>

    @Query(
        """
        select
            l.pharma_id||l.batch_number || l.storage_id as combineId,
            l.pharma_id,
            p.code as pharmaCode,
            p.name as pharmaName,
            unit.id as unitId,
            unit.name as unitName,
            l.batch_number as batchNumber,
            l.receipt_id as receiptId,
            coalesce(l.price_cost,0) as priceCost,
            coalesce(l.price_purchase,0) as pricePurchase,
            coalesce(l.price_sell,0)            as priceSell,
            coalesce(l.quantity_before,0)                as quantityBefore,
            coalesce(l.quantity_before,0)  * coalesce(l.price_cost,0)  as totalAmountBefore,
            case
                when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then coalesce(l.quantity_transaction,0)
                else 0
                end                           as quantityIn,
            case
                when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then coalesce(l.quantity_transaction,0) * coalesce(price_cost,0)
                else 0
                end                           as totalAmountIn,
            case
                when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then coalesce(-l.quantity_transaction,0)
                else 0
                end                           as quantityOut,
            case
                when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then coalesce(-l.quantity_transaction,0) * coalesce(price_cost,0)
                else 0
                end                           as totalAmountOut,
            coalesce(l.quantity_after,0)                as quantityAfter,
            coalesce(l.quantity_after,0) * coalesce(l.price_cost,0)   as totalAmountAfter
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
            and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
            and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
            and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
            and (coalesce(:#{#search.fromDate},null) is null or date(l.last_updated_at) >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or date(l.last_updated_at) <= :#{#search.toDate} )
            and (coalesce(:#{#search.batchNumber},null) is null or l.batch_number = :#{#search.batchNumber} )
        """,
        countQuery = """
        select
            count(1)
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
            and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
            and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
            and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
            and (coalesce(:#{#search.fromDate},null) is null or date(l.last_updated_at) >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or date(l.last_updated_at) <= :#{#search.toDate} )
            and (coalesce(:#{#search.batchNumber},null) is null or l.batch_number = :#{#search.batchNumber} )
        """,
        nativeQuery = true
    )
    fun searchStockIODetail(
        search: SearchStockIODetail, pageable: Pageable,
        logTypeReceipt: String = PharmaTransactionLogType.RECEIPT.name,
        logTypeIssue: String = PharmaTransactionLogType.ISSUE.name,
    ): Page<StockIODetailProjection>

    @Query(
        """
         with firstLast as (
            select firstLast.pharma_id as pharmaId,
                    firstLast.batch_number as batchNumber,
                    firstLast.quantityBefore as quantityBefore,
                    firstLast.quantityBefore * coalesce(firstLast.price_cost,0)  as totalAmountBefore,
                    firstLast.quantityAfter as quantityAfter,
                    firstLast.quantityAfter * coalesce(firstLast.price_cost,0) as totalAmountAfter
            from (
                     select l.pharma_id,
                            l.batch_number,
                            l.price_cost,
                            first_value(l.quantity_before) over (partition by l.pharma_id, l.batch_number order by l.last_updated_at) as quantityBefore ,
                            first_value(l.quantity_after) over (partition by l.pharma_id, l.batch_number order by l.last_updated_at desc ) as quantityAfter,
                            rank() over (partition by l.pharma_id,l.batch_number order by l.last_updated_at) as rank
                     from hms.pharma_transaction_log l
                            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                     where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
                        and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
                        and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
                        and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
                        and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
                        and (coalesce(:#{#search.fromDate},null) is null or date(l.last_updated_at) >= :#{#search.fromDate} )
                        and (coalesce(:#{#search.toDate},null) is null or date(l.last_updated_at) <= :#{#search.toDate} )
                        and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%') )
                        
                 ) firstLast
            where firstLast.rank = 1
        ),
    
        sumInOut as (
            select l.pharma_id as pharmaId,
                   l.batch_number as batchNumber,
                   sum(case
                           when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then coalesce(l.quantity_transaction, 0)
                           else 0
                       end) as quantityIn,
                   sum(case
                           when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type)
                               then coalesce(l.quantity_transaction, 0) * coalesce(l.price_cost, 0)
                           else 0
                       end) as totalAmountIn,
                   sum(case
                           when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then coalesce(-l.quantity_transaction, 0)
                           else 0
                       end) as quantityOut,
                   sum(case
                           when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type)
                               then coalesce(-l.quantity_transaction, 0) * coalesce(l.price_cost, 0)
                           else 0
                       end) as totalAmountOut
            from hms.pharma_transaction_log l
                left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
                and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
                and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
                and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
                and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
                and (coalesce(:#{#search.fromDate},null) is null or date(l.last_updated_at) >= :#{#search.fromDate} )
                and (coalesce(:#{#search.toDate},null) is null or date(l.last_updated_at) <= :#{#search.toDate} )
                and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%') )
            group by l.pharma_id, l.batch_number
        )
        select
            fl.pharmaId||fl.batchNumber || :#{#search.storageId} as combineId,
            fl.pharmaId as pharmaId,
            p.name as pharmaName,
            p.code as pharmaCode,
            unit.name as unitName,
            fl.batchNumber                      as batchNumber,
            fl.quantityBefore                   as quantityBefore,
           fl.totalAmountBefore                           as totalAmountBefore,
           sio.quantityIn                          as quantityIn,
           sio.totalAmountIn                          as totalAmountIn,
           sio.quantityOut                          as quantityOut,
           sio.totalAmountOut                          as totalAmountOut,
           fl.quantityAfter                         as quantityAfter,
           fl.totalAmountAfter                            as totalAmountAfter
        from firstLast fl join sumInOut sio on fl.pharmaId = sio.pharmaId and fl.batchNumber = sio.batchNumber
            left join system.sys_pharma p on fl.pharmaId = p.id and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_deleted = false            
    """,
        countQuery = """
            select count(1) 
            from 
            (select 1
                from hms.pharma_transaction_log l
                    left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                    left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
                    and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
                    and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
                    and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
                    and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
                    and (coalesce(:#{#search.fromDate},null) is null or date(l.last_updated_at) >= :#{#search.fromDate} )
                    and (coalesce(:#{#search.toDate},null) is null or date(l.last_updated_at) <= :#{#search.toDate} )
                    and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%') )
                group by l.pharma_id, l.batch_number) t
    """,
        nativeQuery = true
    )
    fun searchStockIODetailGroup(
        search: SearchStockIODetail, pageable: Pageable,
        logTypeReceipt: String = PharmaTransactionLogType.RECEIPT.name,
        logTypeIssue: String = PharmaTransactionLogType.ISSUE.name,
    ): Page<StockIODetailProjection>


    @Query(
        """
        select main.pharmaId,
               main.pharmaName,
               main.pharmaCode,
               main.activePharmaIngredient,
               main.unitId,
               main.unitName,
               sum(main.totalQuantity) as totalQuantity
        from (select l.pharma_id                as pharmaId,
                     p.name                     as pharmaName,
                     p.code                     as pharmaCode,
                     p.active_pharma_ingredient as activePharmaIngredient,
                     unit.id                    as unitId,
                     unit.name                  as unitName,
                     l.quantity_after           as totalQuantity,
                     ROW_NUMBER() OVER (
                         PARTITION BY pharma_id, batch_number, storage_id
                         ORDER BY l.created_at DESC
                         )                      AS rn
              from hms.pharma_transaction_log l
                       left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                       left join system.sys_category unit
                                 on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
              where l.storage_id = :#{#search.storageId} 
                 and (coalesce(:#{#search.date},null) is null or l.created_at::date <= :#{#search.date} )
                and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') 
                    or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%')
                 )) as main
        where main.rn = 1
        group by pharmaId,
                 pharmaName,
                 pharmaCode,
                 activePharmaIngredient,
                 unitId,
                 unitName
    """, nativeQuery = true
    )
    fun searchReportStorageStockSummary(
        search: SearchReportStorageStock,
        pageable: Pageable,
    ): Page<ReportStorageStockSummaryProjection>

    @Query(
        """
        select * from (
            select  l.pharma_id as pharmaId,
                    p.name as pharmaName,
                    p.code as pharmaCode,
                    p.active_pharma_ingredient as activePharmaIngredient,
                    unit.id as unitId,
                    unit.name as unitName,
                    l.batch_number as batchNumber,
                    l.quantity_after as totalQuantity,
                    ROW_NUMBER() OVER (
                        PARTITION BY pharma_id, batch_number, storage_id
                        ORDER BY l.created_at DESC
                        ) AS rn
            from hms.pharma_transaction_log l
                     left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                     left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where l.storage_id = :#{#search.storageId} 
                 and (coalesce(:#{#search.date},null) is null or l.created_at::date <= :#{#search.date} )
                and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') 
                    or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%')
                 )
            ) as main
        where main.rn = 1
    """, countQuery = """
        select count(1) from (
            select ROW_NUMBER() OVER (
                        PARTITION BY pharma_id, batch_number, storage_id
                        ORDER BY l.created_at DESC
                        ) AS rn
            from hms.pharma_transaction_log l
                     left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                     left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where l.storage_id = :#{#search.storageId} 
                 and (coalesce(:#{#search.date},null) is null or l.created_at::date <= :#{#search.date} )
                and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') 
                    or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%')
                 )
            ) as main
        where main.rn = 1
    """,
        nativeQuery = true
    )
    fun searchReportStorageStockDetail(
        search: SearchReportStorageStock,
        pageable: Pageable,
    ): Page<ReportStorageStockDetailProjection>

    @Query(
        """
        select  l.receipt_id as receiptId,
                l.receipt_code as receiptCode,
                l.receipt_date as receiptDate,
                l.batch_number as batchNumber,
                l.type as type,
                l.stock_document_code as stockDocumentCode,
                l.stock_document_date as stockDocumentDate,
                case when l.type = cast(:transactionLogTypeIn as hms.pharma_transaction_log_type) then storage.name
                    else null end as storageIn,
                case when l.type = cast(:transactionLogTypeOut as hms.pharma_transaction_log_type) then storage.name
                    else null end as storageOut,
                l.quantity_before as quantityBefore,
                l.quantity_transaction as quantityTransaction,
                l.quantity_after as quantityAfter,
                psd.delivery_person as deliveryPerson,
                psd.goods_receiver as goodsReceiver
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join hms.pharma_stock_document psd on psd.id = l.stock_document_id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            left join system.sys_storage storage on storage.id = l.storage_id and storage.is_active = true and storage.is_deleted = false
        where l.storage_id = :#{#search.storageId} 
            and (coalesce(:#{#search.fromDate},null) is null or l.stock_document_code >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.stock_document_code <= :#{#search.toDate} )
            and (coalesce(:#{#search.pharmaId},null) is null or l.pharma_id = :#{#search.pharmaId} )
    """, nativeQuery = true
    )
    fun searchStockCard(
        search: SearchStockCard,
        pageable: Pageable,
        transactionLogTypeIn: String = PharmaTransactionLogType.RECEIPT.name,
        transactionLogTypeOut: String = PharmaTransactionLogType.ISSUE.name,
    ): Page<StockCardProjection>

}