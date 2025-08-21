package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIOSummary.SearchStockIOSummary
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockIOSummary.StockIOSummaryProjection
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog

interface PharmaTransactionLogRepository : JpaRepository<PharmaTransactionLog, String> {
    @Query(
        """
        with firstLastCte AS (SELECT l2.storage_id,
                             l2.batch_number,
                             l2.pharma_id,
                             first_value(l2.quantity_before)
                                over (partition by l2.pharma_id ORDER BY l2.last_updated_at )            as startQuantity,
                             last_value(l2.quantity_after) 
                                over (partition by l2.pharma_id ORDER BY l2.last_updated_at)             as endQuantity
                      FROM hms.pharma_transaction_log l2
                          LEFT JOIN system.sys_pharma p ON l2.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
                          LEFT JOIN system.sys_category unit ON unit.id = p.unit_storage_id AND unit.is_active = true AND unit.is_deleted = false
                      WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR l2.storage_id IN (:#{#search.storageId}))
                        AND (COALESCE(:#{#search.pharmaCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaCode}, '%')))
                        AND (COALESCE(:#{#search.pharmaType}, NULL) IS NULL OR p.pharma_type = :#{#search.pharmaType})
                        AND (COALESCE(:#{#search.pharmaName}, NULL) IS NULL OR LOWER(UNACCENT(p.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaName}, '%')))
                        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR l2.last_updated_at >= :#{#search.fromDate})
                        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR l2.last_updated_at <= :#{#search.toDate})
                      ),
         sum AS (SELECT c.storage_id, c.batch_number, c.pharma_id, sum(c.startQuantity) AS startQuantity,
                    sum(c.endQuantity) AS endQuantity
                 FROM firstLastCte c
                 GROUP BY c.storage_id, c.batch_number, c.pharma_id)
            
        SELECT 
            l.pharma_id AS pharmaId,
            p.code AS pharmaCode,
            p.name AS pharmaName,
            unit.id AS unitId,
            unit.name AS unitName,
            sum.startQuantity AS startQuantity,
            sum.endQuantity AS endQuantity,
            (SELECT sum(case when l.type = CAST(:logTypeReceipt AS hms.pharma_transaction_log_type) then l.quantity_transaction
                              else 0 
                       end)) AS totalIn,
            (SELECT sum(case when l.type = CAST(:logTypeIssue AS hms.pharma_transaction_log_type) then l.quantity_transaction
                              else 0 
                       end)) AS totalOut
        FROM hms.pharma_transaction_log l
            LEFT JOIN system.sys_pharma p ON l.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category unit ON unit.id = p.unit_storage_id AND unit.is_active = true AND unit.is_deleted = false
            LEFT JOIN sum ON l.storage_id = sum.storage_id AND l.batch_number = sum.batch_number AND
                          l.pharma_id = sum.pharma_id
        WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR l.storage_id IN (:#{#search.storageId}))
        AND (COALESCE(:#{#search.pharmaCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaCode}, '%')))
        AND (COALESCE(:#{#search.pharmaType}, NULL) IS NULL OR p.pharma_type = :#{#search.pharmaType})
        AND (COALESCE(:#{#search.pharmaName}, NULL) IS NULL OR LOWER(UNACCENT(p.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaName}, '%')))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR l.last_updated_at >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR l.last_updated_at <= :#{#search.toDate})
        GROUP BY l.pharma_id,p.code, l.pharma_id, p.name, unit.id, unit.name,sum.startQuantity,sum.endQuantity
        """,
        countQuery = """
        SELECT count(1)
        FROM hms.pharma_transaction_log l
            LEFT JOIN system.sys_pharma p ON l.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category unit ON unit.id = p.unit_storage_id AND unit.is_active = true AND unit.is_deleted = false
        WHERE (COALESCE(:#{#search.storageId}, NULL) IS NULL OR l.storage_id IN (:#{#search.storageId}))
        AND (COALESCE(:#{#search.pharmaCode}, NULL) IS NULL OR LOWER(UNACCENT(p.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaCode}, '%')))
        AND (COALESCE(:#{#search.pharmaType}, NULL) IS NULL OR p.pharma_type = :#{#search.pharmaType})
        AND (COALESCE(:#{#search.pharmaName}, NULL) IS NULL OR LOWER(UNACCENT(p.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.pharmaName}, '%')))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR l.last_updated_at >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR l.last_updated_at <= :#{#search.toDate})
        """,
        nativeQuery = true
    )
    fun searchStockIOSummary(
        search: SearchStockIOSummary,
        pageable: Pageable,
        logTypeReceipt: String = PharmaTransactionLogType.RECEIPT.name,
        logTypeIssue: String = PharmaTransactionLogType.ISSUE.name,
    ): Page<StockIOSummaryProjection>
}