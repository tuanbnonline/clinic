package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockClearanceItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockConsumptionItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentDetailProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDrugDisposalItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockIssueDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockReturnItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockSupplierDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import java.util.*

interface StockDocumentDetailRepository : JpaRepository<StockDocumentDetail, UUID> {


    @Query(
        """
        select
            psdd.id AS id,
            psdd.psd_id AS psdId,
            psdd.pharma_id AS pharmaId,
            pharma.name AS pharmaName,
            pharma.code AS pharmaCode,
            psdd.batch_number AS batchNumber,
            psdd.register_number AS registerNumber,
            psdd.import_number AS importNumber,
            psdd.unit_id AS unitId,
            c.name AS unitName,
            psdd.request_quantity AS requestQuantity,
            psdd.quantity AS quantity,
            psdd.price_purchase AS purchasePrice,
            psdd.price_cost AS costPrice,
            psdd.price_sell AS sellPrice,
            psdd.total_payment AS totalPayment,
            psdd.price_type_id AS priceTypeId,
            c1.name AS priceTypeName,
            psdd.vat_rate AS vatRate,
            psdd.vat_value AS vatValue,
            psdd.total_purchase_value AS totalPurchaseValue,
            psdd.total_cost_value AS totalCostValue,
            psdd.status AS status,
            psdd.pharma_resource_id AS pharmaResourceId,
            pr.name AS pharmaResourceName,
            psdd.doc_ref AS docReceiptId,
            psdd.description AS description,
            psdd.is_active AS isActive,
            psdd.is_deleted AS isDeleted
        FROM hms.pharma_stock_document_detail psdd
                 LEFT JOIN system.sys_pharma pharma
                           ON psdd.pharma_id = pharma.id AND pharma.is_active = true AND pharma.is_deleted = false
                 LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
                 LEFT JOIN system.sys_category c1
                           ON psdd.price_type_id = c1.id AND c1.is_active = true AND c1.is_deleted = false
                 LEFT JOIN hms.pharma_resource pr
                           ON psdd.pharma_resource_id = pr.id AND pr.is_active = true AND pr.is_deleted = false
        WHERE (COALESCE(:#{#search.stockDocumentId}, NULL) IS NULL OR psdd.psd_id = :#{#search.stockDocumentId})
        AND psdd.is_active = true AND psdd.is_deleted = false
    """,
        nativeQuery = true
    )
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): Page<StockDocumentDetailProjection>


    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id: UUID): StockDocumentDetail?

    @Query(
        """
        SELECT coalesce(sum(COALESCE(sdd.quantity,0)),0) 
        FROM StockDocumentDetail sdd
        WHERE sdd.psdId = :psdId AND sdd.pharmaId = :pharmaId
        AND sdd.isActive = true AND sdd.isDeleted = false
    """
    )
    fun getNumBookingByPsdIdAndPharmaId(psdId: UUID, pharmaId: UUID): Double

    fun findByPharmaIdAndPsdIdAndIsActiveTrueAndIsDeletedFalse(
        pharmaId: UUID,
        psdId: UUID
    ): MutableList<StockDocumentDetail>


    @Query(
        """
        SELECT psdd.*,
               c.name AS unitName,
               p.name AS pharmaName
        FROM hms.pharma_stock_document_detail psdd 
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockIssueDetailItemByPsdId(psdId: UUID): List<StockIssueDetailItemProjection>

    @Query(
        """
        SELECT psdd.*,
               c.name AS unitName,
               p.name AS pharmaName,
               ssq.expire_date AS expireDate,
               ssq.quantity AS stockAmount
        FROM hms.pharma_stock_document_detail psdd 
            JOIN hms.pharma_stock_document psd ON psdd.psd_id = psd.id AND psd.is_active = true AND psd.is_deleted = false
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN hms.storage_stock_quantity ssq ON psdd.pharma_id = ssq.pharma_id AND psd.storage_out_id = ssq.storage_id AND psdd.batch_number = ssq.batch_number
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockTransferDetailItemByPsdId(psdId: UUID): List<StockTransferDetailItemProjection>

    @Query(
        """
        SELECT psdd.*,
               c.name AS unitName,
               p.name AS pharmaName,
               psdd.quantity * psdd.cost_price AS totalCostPrice
        FROM pharma_stock_document_detail psdd 
            JOIN pharma_stock_document psd ON psdd.psd_id = psd.id AND psd.is_active = true AND psd.is_deleted = false
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockDrugDisposalItemByPsdId(psdId: UUID): List<StockDrugDisposalItemProjection>

    @Query(
        """
        SELECT psdd.*,
               c.name AS unitName,
               p.name AS pharmaName,
               reason.name AS reasonName
        FROM pharma_stock_document_detail psdd 
            JOIN pharma_stock_document psd ON psdd.psd_id = psd.id AND psd.is_active = true AND psd.is_deleted = false
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_category reason ON psdd.reason = reason.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockClearanceItemByPsdId(psdId: UUID): List<StockClearanceItemProjection>

    @Query(
        """
        SELECT psdd.id,
            psdd.batch_number AS batchNumber,
            psdd.register_number AS registerNumber,
            psdd.import_number AS importNumber,
            psdd.unit_id AS unitId,
            psdd.price_sell AS priceSell,
            psdd.vat_rate AS vatRate,
            psdd.vat_value AS vatValue,
            psdd.total_payment AS totalPayment,
           psdd.quantity AS returnQuantity,
           psddOri.quantity AS quantity,
           c.name AS unitName,
           p.name AS pharmaName,
           p.code AS pharmaCode,
           p.id AS pharmaId
        FROM pharma_stock_document_detail psdd 
            JOIN pharma_stock_document psd ON psdd.psd_id = psd.id AND psd.is_active = true AND psd.is_deleted = false
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN pharma_stock_document_detail psddOri ON psddOri.psd_id = psd.stock_document_ref AND psddOri.is_active = true AND psddOri.is_deleted = false
                AND psddOri.pharma_id = psdd.pharma_id AND psddOri.batch_number = psdd.batch_number
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockReturnDetailItemByPsdId(psdId: UUID): List<StockReturnItemProjection>

    @Query(
        """
        SELECT psdd.id,
            psdd.batch_number AS batchNumber,
            psdd.register_number AS registerNumber,
            psdd.import_number AS importNumber,
            psdd.unit_id AS unitId,
            psdd.price_sell AS priceSell,
            psdd.price_cost AS priceCost,
            psdd.price_purchase AS pricePurchase,
            psdd.vat_rate AS vatRate,
            psdd.vat_value AS vatValue,
            psdd.total_payment AS totalPayment,
            psdd.quantity AS quantity,
            psdd.request_quantity AS requestQuantity,
            psdd.price_type_id AS priceTypeId,
            psdd.expire_date AS expireDate,
            psdd.other_tax_rate AS otherTaxRate,
            psdd.other_tax_value AS otherTaxValue,
           c.name AS unitName,
           p.name AS pharmaName,
           p.code AS pharmaCode,
           p.id AS pharmaId,
           priceType.name AS priceTypeName,
           psdd.total_cost_value AS totalCostValue,
           psdd.total_purchase_value AS totalPurchaseValue
           
        FROM pharma_stock_document_detail psdd 
            JOIN pharma_stock_document psd ON psdd.psd_id = psd.id AND psd.is_active = true AND psd.is_deleted = false
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category priceType ON psdd.price_type_id = priceType.id AND p.is_active = true AND p.is_deleted = false
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockSupplierDetailItemByPsdId(psdId: UUID): List<StockSupplierDetailItemProjection>
    fun deleteAllByPsdIdAndIsDeleted(psdId: UUID, isDeleted: Boolean = false)

    @Query(
        """
        SELECT psdd.*,
               c.name AS unitName,
               p.name AS pharmaName,
               p.code AS pharmaCode
        FROM pharma_stock_document_detail psdd 
            JOIN pharma_stock_document psd ON psdd.psd_id = psd.id AND psd.is_active = true AND psd.is_deleted = false
            LEFT JOIN system.sys_category c ON psdd.unit_id = c.id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_pharma p ON psdd.pharma_id = p.id AND p.is_active = true AND p.is_deleted = false
        WHERE psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockConsumptionDetailItemByPsdId(psdId: UUID): List<StockConsumptionItemProjection>


}