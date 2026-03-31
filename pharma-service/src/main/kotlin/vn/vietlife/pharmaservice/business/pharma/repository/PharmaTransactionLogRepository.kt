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
                with inRange as (select l2.storage_id,
                                        l2.batch_number,
                                        l2.pharma_id                                                                                             as pharmaId,
                                        l2.quantity_after,
                                        l2.quantity_before,
                                        l2.quantity_transaction,
                                        l2.price_cost,
                                        l2.type,
                                        l2.created_at,
                                        ROW_NUMBER()
                                        OVER (PARTITION BY l2.pharma_id,l2.batch_number,l2.storage_id,l2.receipt_id ORDER BY l2.created_at ASC)  as first_rn,
                                        ROW_NUMBER()
                                        OVER (PARTITION BY l2.pharma_id,l2.batch_number,l2.storage_id,l2.receipt_id ORDER BY l2.created_at DESC) as last_rn
                                 from hms.pharma_transaction_log l2
                                          left join system.sys_pharma p
                                                    on l2.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                                          left join system.sys_category unit
                                                    on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                                 where (coalesce(:#{#search.storageId},null) is null or l2.storage_id in (:#{#search.storageId}))
                                        and (coalesce(:#{#search.fromDate},null) is null or l2.created_at::date >= :#{#search.fromDate} )
                                        and (coalesce(:#{#search.toDate},null) is null or l2.created_at::date <= :#{#search.toDate} )  
                                        and (coalesce(:#{#search.pharmaId}, null) is null or l2.pharma_id = :#{#search.pharmaId})),
                     aggregatedData AS (select pharmaId,
                                               p.code                                                                 as pharmaCode,
                                               p.name                                                                 as pharmaName,
                                               unit.id                                                                as unitId,
                                               unit.name                                                              as unitName,
                                               coalesce(sum(case when first_rn = 1 then quantity_before end), 0)      as startQuantity,
                                               coalesce(sum(case when first_rn = 1 then price_cost * quantity_before end),
                                                        0)      as totalAmountBefore,
                                               coalesce(sum(case when last_rn = 1 then quantity_after end), 0)        as endQuantity,
                                               coalesce(sum(case when last_rn = 1 then price_cost * quantity_after end),
                                                        0)       as totalAmountAfter,
                                               coalesce(sum(quantity_transaction) filter (where type = 'RECEIPT'), 0) as totalIn,
                                               coalesce(sum(price_cost * quantity_transaction) filter (where type = cast(:logTypeReceipt as hms.pharma_transaction_log_type)),
                                                        0) as totalAmountIn,
                                               coalesce(sum(quantity_transaction) filter (where type = 'ISSUE'), 0)   as totalOut,
                                               coalesce(sum(price_cost * quantity_transaction) filter (where type = cast(:logTypeIssue as hms.pharma_transaction_log_type)),
                                                        0)   as totalAmountOut
                                        from inRange
                                                 left join system.sys_pharma p
                                                           on inRange.pharmaId = p.id and p.is_active = true and p.is_deleted = false
                                                 left join system.sys_category unit
                                                           on unit.id = p.unit_storage_id and unit.is_active = true and
                                                              unit.is_deleted = false
                                        group by pharmaId, p.code, p.name, unit.id, unit.name)
                select *
                from aggregatedData
        """,
        countQuery = """
        with inRange as (select l2.storage_id,
                                        l2.batch_number,
                                        l2.pharma_id                                                                                             as pharmaId,
                                        l2.quantity_after,
                                        l2.quantity_before,
                                        l2.quantity_transaction,
                                        l2.type,
                                        l2.created_at
                                 from hms.pharma_transaction_log l2
                                          left join system.sys_pharma p
                                                    on l2.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                                          left join system.sys_category unit
                                                    on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                                 where (coalesce(:#{#search.storageId},null) is null or l2.storage_id in (:#{#search.storageId}))
                                        and (coalesce(:#{#search.fromDate},null) is null or l2.created_at::date >= :#{#search.fromDate} )
                                        and (coalesce(:#{#search.toDate},null) is null or l2.created_at::date <= :#{#search.toDate} )  
                                        and (coalesce(:#{#search.pharmaId}, null) is null or l2.pharma_id = :#{#search.pharmaId})),
                     aggregatedData AS (select pharmaId
                                        from inRange
                                        group by pharmaId)
                select count(1)
                from aggregatedData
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
                with inRange as (select l2.storage_id,
                                        l2.batch_number,
                                        l2.pharma_id                                                                                             as pharmaId,
                                        l2.quantity_after,
                                        l2.quantity_before,
                                        l2.quantity_transaction,
                                        l2.type,
                                        l2.created_at,
                                        l2.receipt_id,
                                        l2.receipt_code,
                                        l2.price_sell,
                                        l2.price_cost,
                                        l2.price_purchase,
                                        ROW_NUMBER()
                                        OVER (PARTITION BY l2.pharma_id,l2.batch_number,l2.storage_id,l2.receipt_id ORDER BY l2.created_at ASC)  as first_rn,
                                        ROW_NUMBER()
                                        OVER (PARTITION BY l2.pharma_id,l2.batch_number,l2.storage_id,l2.receipt_id ORDER BY l2.created_at DESC) as last_rn
                                 from hms.pharma_transaction_log l2
                                          left join system.sys_pharma p
                                                    on l2.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                                          left join system.sys_category unit
                                                    on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                                where (coalesce(:#{#search.storageId},null) is null or l2.storage_id in (:#{#search.storageId}))
                                and (coalesce(:#{#search.pharmaId},null) is null or l2.pharma_id = :#{#search.pharmaId})
                                and (coalesce(:#{#search.fromDate},null) is null or l2.created_at::date >= :#{#search.fromDate} )
                                and (coalesce(:#{#search.toDate},null) is null or l2.created_at::date <= :#{#search.toDate} )
                                and (coalesce(:#{#search.batchNumber},null) is null or l2.batch_number = :#{#search.batchNumber} )
                                   ),
                     aggregatedData AS (select pharmaId || batch_number || :#{#search.storageId}                  as combineId,
                                               pharmaId,
                                               batch_number                                                                        as batchNumber,
                                               inRange.receipt_code                                                                as receiptCode,
                                               p.code                                                                              as pharmaCode,
                                               p.name                                                                              as pharmaName,
                                               unit.id                                                                             as unitId,
                                               unit.name                                                                           as unitName,
                                               coalesce(max(case when first_rn = 1 then price_cost end), 0)                        as priceCost,
                                               coalesce(max(case when first_rn = 1 then price_purchase end), 0)                   as pricePurchase,
                                               coalesce(max(case when first_rn = 1 then price_sell end), 0)                       as priceSell,
                                               coalesce(sum(case when first_rn = 1 then quantity_before end), 0)                   as quantityBefore,
                                               coalesce(sum(case when last_rn = 1 then quantity_after end), 0)                     as quantityAfter,
                                               coalesce(sum(quantity_transaction) filter (where type = cast(:logTypeReceipt as hms.pharma_transaction_log_type)), 0)              as quantityIn,
                                               coalesce(sum(quantity_transaction) filter (where type = cast(:logTypeIssue as hms.pharma_transaction_log_type)), 0)                as quantityOut,
                
                                               coalesce(sum(case when first_rn = 1 then price_cost * quantity_before end),
                                                        0)                                                                         as totalAmountBefore,
                                               coalesce(sum(case when last_rn = 1 then price_cost * quantity_after end),
                                                        0)                                                                         as totalAmountAfter,
                                               coalesce(sum(price_cost * quantity_transaction) filter (where type = cast(:logTypeReceipt as hms.pharma_transaction_log_type)),
                                                        0)                                                                         as totalAmountIn,
                                               coalesce(sum(price_cost * quantity_transaction) filter (where type = cast(:logTypeIssue as hms.pharma_transaction_log_type)),
                                                        0)                                                                         as totalAmountOut
                
                                        from inRange
                                                 left join system.sys_pharma p
                                                           on inRange.pharmaId = p.id and p.is_active = true and p.is_deleted = false
                                                 left join system.sys_category unit
                                                           on unit.id = p.unit_storage_id and unit.is_active = true and
                                                              unit.is_deleted = false
                                        group by pharmaId, batch_number, inRange.receipt_id, inRange.receipt_code, p.code, p.name,
                                                 unit.id, unit.name
                                        order by receipt_code desc
                                         )
                select *
                from aggregatedData
        """,
        countQuery = """
        select
            count(1)
        from hms.pharma_transaction_log l
            where (coalesce(:#{#search.storageId},null) is null or l.storage_id in (:#{#search.storageId}))
            and (coalesce(:#{#search.pharmaId},null) is null or l.pharma_id = :#{#search.pharmaId})
            and (coalesce(:#{#search.fromDate},null) is null or l.created_at::date >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.created_at::date <= :#{#search.toDate} )
            and (coalesce(:#{#search.batchNumber},null) is null or l.batch_number = :#{#search.batchNumber} )
            group by pharma_id,batch_number, receipt_id,storage_id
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
         with inRange as (select l2.storage_id,
                                        l2.batch_number,
                                        l2.pharma_id                                                                                             as pharmaId,
                                        l2.quantity_after,
                                        l2.quantity_before,
                                        l2.quantity_transaction,
                                        l2.type,
                                        l2.created_at,
                                        l2.price_cost,
                                        ROW_NUMBER()
                                        OVER (PARTITION BY l2.pharma_id,l2.batch_number,l2.storage_id,l2.receipt_id ORDER BY l2.created_at ASC)  as first_rn,
                                        ROW_NUMBER()
                                        OVER (PARTITION BY l2.pharma_id,l2.batch_number,l2.storage_id,l2.receipt_id ORDER BY l2.created_at DESC) as last_rn
                                 from hms.pharma_transaction_log l2
                                          left join system.sys_pharma p
                                                    on l2.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                                          left join system.sys_category unit
                                                    on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                                 where (coalesce(:#{#search.storageId},null) is null or l2.storage_id in (:#{#search.storageId}))
                                        and (coalesce(:#{#search.fromDate},null) is null or l2.created_at::date >= :#{#search.fromDate} )
                                        and (coalesce(:#{#search.toDate},null) is null or l2.created_at::date <= :#{#search.toDate} )  
                                        and (coalesce(:#{#search.pharmaId}, null) is null or l2.pharma_id = :#{#search.pharmaId})),
                     aggregatedData AS (select pharmaId,
                                               batch_number                                                           as batchNumber,
                                               p.code                                                                 as pharmaCode,
                                               p.name                                                                 as pharmaName,
                                               unit.id                                                                as unitId,
                                               unit.name                                                              as unitName,
                                               coalesce(sum(case when first_rn = 1 then quantity_before end), 0)      as startQuantity,
                                               coalesce(sum(case when first_rn = 1 then price_cost * quantity_before end),
                                                        0)      as totalAmountBefore,
                                               coalesce(sum(case when last_rn = 1 then quantity_after end), 0)        as endQuantity,
                                               coalesce(sum(case when last_rn = 1 then price_cost * quantity_after end),
                                                        0)       as totalAmountAfter,
                                               coalesce(sum(quantity_transaction) filter (where type = 'RECEIPT'), 0) as totalIn,
                                               coalesce(sum(price_cost * quantity_transaction) filter (where type = cast(:logTypeReceipt as hms.pharma_transaction_log_type)),
                                                        0) as totalAmountIn,
                                               coalesce(sum(quantity_transaction) filter (where type = 'ISSUE'), 0)   as totalOut,
                                               coalesce(sum(price_cost * quantity_transaction) filter (where type = cast(:logTypeIssue as hms.pharma_transaction_log_type)),
                                                        0)   as totalAmountOut
                                        from inRange
                                                 left join system.sys_pharma p
                                                           on inRange.pharmaId = p.id and p.is_active = true and p.is_deleted = false
                                                 left join system.sys_category unit
                                                           on unit.id = p.unit_storage_id and unit.is_active = true and
                                                              unit.is_deleted = false
                                        group by pharmaId,batch_number, p.code, p.name, unit.id, unit.name)
                select d.pharmaId || d.batchNumber || :#{#search.storageId} as combineId,
                        d.pharmaId,
                        d.pharmaName,
                        d.pharmaCode,
                        d.unitName,
                        d.batchNumber,
                        d.startQuantity as quantityBefore,
                        d.totalAmountBefore as totalAmountBefore,
                        
                        d.totalIn as quantityIn,
                        d.totalAmountIn as totalAmountIn,
                        d.totalOut as quantityOut,
                        d.totalAmountOut as totalAmountOut,
                    
                        d.endQuantity as quantityAfter,
                        d.totalAmountAfter as totalAmountAfter
                from aggregatedData d       
    """,
        countQuery = """
            with inRange as (select l2.storage_id,
                                        l2.batch_number,
                                        l2.pharma_id                                                                                             as pharmaId,
                                        l2.quantity_after,
                                        l2.quantity_before,
                                        l2.quantity_transaction,
                                        l2.type,
                                        l2.created_at
                                 from hms.pharma_transaction_log l2
                                          left join system.sys_pharma p
                                                    on l2.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                                          left join system.sys_category unit
                                                    on unit.id = p.unit_storage_id and unit.is_active = true and unit.is_deleted = false
                                 where (coalesce(:#{#search.storageId},null) is null or l2.storage_id in (:#{#search.storageId}))
                                        and (coalesce(:#{#search.fromDate},null) is null or l2.created_at::date >= :#{#search.fromDate} )
                                        and (coalesce(:#{#search.toDate},null) is null or l2.created_at::date <= :#{#search.toDate} )  
                                        and (coalesce(:#{#search.pharmaId}, null) is null or l2.pharma_id = :#{#search.pharmaId})),
                     aggregatedData AS (select pharmaId
                                        from inRange
                                        group by pharmaId)
                select count(1)
                from aggregatedData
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
                             PARTITION BY l.pharma_id, l.batch_number, l.storage_id,l.receipt_id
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
            group by pharmaId, pharmaName,pharmaCode,unitId,unitName,activePharmaIngredient
    """, countQuery = """
        select count(1)
            from (select l.pharma_id                as pharmaId,
                         p.name                     as pharmaName,
                         p.code                     as pharmaCode,
                         p.active_pharma_ingredient as activePharmaIngredient,
                         ROW_NUMBER() OVER (
                             PARTITION BY l.pharma_id, l.batch_number, l.storage_id,l.receipt_id
                             ORDER BY l.created_at DESC
                             )                      AS rn
                  from hms.pharma_transaction_log l
                           left join system.sys_pharma p on l.pharma_id = p.id and p.is_active = true and p.is_deleted = false
                  where l.storage_id = :#{#search.storageId} 
                     and (coalesce(:#{#search.date},null) is null or l.created_at::date <= :#{#search.date} )
                    and (coalesce(:#{#search.keyword},null) is null or lower(p.code) like concat('%',lower(:#{#search.keyword}),'%') 
                        or lower(p.name) like concat('%',lower(:#{#search.keyword}),'%')
                     )) as main
            where main.rn = 1
            group by pharmaId, pharmaName,pharmaCode,activePharmaIngredient
    """, nativeQuery = true
    )
    fun searchReportStorageStockSummary(
        search: SearchReportStorageStock,
        pageable: Pageable,
    ): Page<ReportStorageStockSummaryProjection>

    @Query(
        """
        select main.pharmaId,
                   main.pharmaName,
                   main.pharmaCode,
                   main.batchNumber,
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
                         l.batch_number             as batchNumber,
                         l.quantity_after           as totalQuantity,
                         ROW_NUMBER() OVER (
                             PARTITION BY l.pharma_id, l.batch_number, l.storage_id,l.receipt_id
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
            group by pharmaId,batchNumber, pharmaName,pharmaCode,unitId,unitName,activePharmaIngredient
    """, countQuery = """
        select count(1)
            from (select l.pharma_id                as pharmaId,
                         p.name                     as pharmaName,
                         p.code                     as pharmaCode,
                         p.active_pharma_ingredient as activePharmaIngredient,
                         unit.id                    as unitId,
                         unit.name                  as unitName,
                         l.batch_number             as batchNumber,
                         ROW_NUMBER() OVER (
                             PARTITION BY l.pharma_id, l.batch_number, l.storage_id,l.receipt_id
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
            group by pharmaId,batchNumber, pharmaName,pharmaCode,unitId,unitName,activePharmaIngredient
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
                    end as storageIn,
                case when l.type = cast(:transactionLogTypeOut as hms.pharma_transaction_log_type) then storage.name
                    end as storageOut,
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
            and (coalesce(:#{#search.fromDate},null) is null or l.created_at::date >= :#{#search.fromDate} )
            and (coalesce(:#{#search.toDate},null) is null or l.created_at::date <= :#{#search.toDate} )
            and (coalesce(:#{#search.pharmaId},null) is null or l.pharma_id = :#{#search.pharmaId} )
        order by l.created_at
    """, nativeQuery = true
    )
    fun searchStockCard(
        search: SearchStockCard,
        pageable: Pageable,
        transactionLogTypeIn: String = PharmaTransactionLogType.RECEIPT.name,
        transactionLogTypeOut: String = PharmaTransactionLogType.ISSUE.name,
    ): Page<StockCardProjection>

}