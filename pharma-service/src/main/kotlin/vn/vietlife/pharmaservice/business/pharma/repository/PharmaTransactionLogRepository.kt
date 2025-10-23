package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.pharmaservice.business.pharma.dto.request.reportStorageStock.SearchReportStorageStock
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockCard.SearchStockCard
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIODetail.SearchStockIODetail
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIOSummary.SearchStockIOSummary
import vn.vietlife.pharmaservice.business.pharma.dto.response.reportStorageStock.ReportStorageStockDetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.reportStorageStock.ReportStorageStockSummaryProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockCard.StockCardProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockIODetail.StockIODetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockIOSummary.StockIOSummaryProjection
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
        with cte
         as (select first_value(l.quantity_before)
                    over (partition by l.pharma_id,l.batch_number,l.receipt_id order by l.last_updated_at) as quantityBefore,
                    last_value(l.quantity_after)
                    over (partition by l.pharma_id,l.batch_number,l.receipt_id order by l.last_updated_at) as quantityAfter,
                    l.pharma_id as pharma_id,
                    l.batch_number as batch_number,
                    l.receipt_id as receipt_id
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
            )

        select
            l.pharma_id||l.batch_number || l.storage_id as combineId,
            l.pharma_id,
            p.code as pharmaCode,
            p.name as pharmaName,
            unit.id as unitId,
            unit.name as unitName,
            l.batch_number,
            l.receipt_id,
            l.price_cost,
            cte.quantityBefore                as quantityBefore,
               cte.quantityBefore * l.price_cost as totalBefore,
               case
                   when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then l.quantity_transaction
                   else 0
                   end                           as quantityIn,
               case
                   when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then l.quantity_transaction * price_cost
                   else 0
                   end                           as totalAmountIn,
               case
                   when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then l.quantity_transaction
                   else 0
                   end                           as totalAmountOut,
               case
                   when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then l.quantity_transaction * price_cost
                   else 0
                   end                           as totalAmountOut,
               cte.quantityAfter                 as quantityAfter,
               cte.quantityAfter * l.price_cost  as totalAfter
        from cte
            join hms.pharma_transaction_log l
                      on cte.receipt_id = l.receipt_id and cte.batch_number = l.batch_number and cte.pharma_id = l.pharma_id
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
        with cte
         as (select  l.pharma_id as pharma_id,
                    l.batch_number as batch_number,
                    l.receipt_id as receipt_id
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
            )

        select
            count(1)
        from cte
            join hms.pharma_transaction_log l
                      on cte.receipt_id = l.receipt_id and cte.batch_number = l.batch_number and cte.pharma_id = l.pharma_id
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
        with cte
         as (select first_value(l.quantity_before)
                    over (partition by l.pharma_id,l.batch_number order by l.last_updated_at) as quantityBefore,
                    last_value(l.quantity_after)
                    over (partition by l.pharma_id,l.batch_number order by l.last_updated_at) as quantityAfter,
                    l.pharma_id as pharma_id,
                    l.batch_number as batch_number
             from hms.pharma_transaction_log l
                  left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                  left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
            and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
            and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
            and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
            and (coalesce(:#{#search.fromDate},null) is null or l.last_updated_at >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.last_updated_at <= :#{#search.toDate} )
        )
        select
            l.pharma_id||l.batch_number || l.storage_id as combineId,
            l.pharma_id as pharmaId,
            p.name as pharmaName,
            p.code as pharmaCode,
            unit.name as unitName,
            l.batch_number,
            sum(cte.quantityBefore)                as quantityBefore,
           sum(cte.quantityBefore * l.price_cost) as totalBefore,
           sum(case
                   when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then l.quantity_transaction
                   else 0
                   end )                          as quantityIn,
           sum(case
                   when l.type = cast(:logTypeReceipt as hms.pharma_transaction_log_type) then l.quantity_transaction * price_cost
                   else 0
                   end)                           as totalAmountIn,
           sum(case
                   when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then l.quantity_transaction
                   else 0
                   end)                           as totalAmountOut,
           sum(case
                   when l.type = cast(:logTypeIssue as hms.pharma_transaction_log_type) then l.quantity_transaction * price_cost
                   else 0
                   end)                           as totalAmountOut,
           sum(cte.quantityAfter)                 as quantityAfter,
           sum(cte.quantityAfter * l.price_cost)  as totalAfter
        from cte
            join hms.pharma_transaction_log l
                      on cte.batch_number = l.batch_number and cte.pharma_id = l.pharma_id
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
            and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
            and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
            and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
            and (coalesce(:#{#search.fromDate},null) is null or l.last_updated_at >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.last_updated_at <= :#{#search.toDate} )
        group by l.pharma_id, l.batch_number, l.storage_id, p.id,unit.name
    """,
        countQuery = """
        with cte
         as (select l.pharma_id as pharma_id,
                    l.batch_number as batch_number
             from hms.pharma_transaction_log l
                  left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                  left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
            and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
            and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
            and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
            and (coalesce(:#{#search.fromDate},null) is null or l.last_updated_at >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.last_updated_at <= :#{#search.toDate} )
        )
        select count(1)
        from (select count(1) as count
            from cte
                join hms.pharma_transaction_log l
                          on cte.batch_number = l.batch_number and cte.pharma_id = l.pharma_id
                left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
                and (coalesce(:#{#search.pharmaCode},null) is null or lower(p.code) like concat('%',lower(:#{#search.pharmaCode}),'%') )
                and (coalesce(:#{#search.pharmaType},null) is null or p.pharma_type = :#{#search.pharmaType})
                and (coalesce(:#{#search.pharmaId},null) is null or p.id = :#{#search.pharmaId})
                and (coalesce(:#{#search.pharmaName},null) is null or lower(p.name) like concat('%',lower(:#{#search.pharmaName}),'%') )
                and (coalesce(:#{#search.fromDate},null) is null or l.last_updated_at >= :#{#search.fromDate} )
                and (coalesce(:#{#search.toDate},null) is null or l.last_updated_at <= :#{#search.toDate} )
            group by l.pharma_id, l.batch_number, l.storage_id, p.id,unit.name
        ) t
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
        select  
                l.pharma_id as pharmaId,
                p.name as pharmaName,
                p.code as pharmaCode,                
                p.active_pharma_ingredient as activePharmaIngredient,
                unit.id as unitId,
                unit.name as unitName,
                sum(l.quantity_after) as totalQuantity
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
        where l.storage_id = :#{#search.storageId} 
             and (coalesce(:#{#search.date},null) is null or l.stock_document_date = :#{#search.date} )
            and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') 
                or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%')
             )
        group by l.pharma_id,l.storage_id,p.id,unit.id,unit.name
    """, nativeQuery = true
    )
    fun searchReportStorageStockSummary(
        search: SearchReportStorageStock,
        pageable: Pageable,
    ): Page<ReportStorageStockSummaryProjection>

    @Query(
        """
        select  l.pharma_id as pharmaId,
                p.name as pharmaName,
                p.code as pharmaCode,
                p.active_pharma_ingredient as activePharmaIngredient,
                unit.id as unitId,
                unit.name as unitName,
                l.batch_number as batchNumber,
                l.quantity_after as totalQuantity
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category unit on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
        where l.storage_id = :#{#search.storageId} 
             and (coalesce(:#{#search.date},null) is null or l.stock_document_date = :#{#search.date} )
            and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') 
                or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%')
             )
    """, nativeQuery = true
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
                l.quantity_after as quantityAfter
        from hms.pharma_transaction_log l
            left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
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