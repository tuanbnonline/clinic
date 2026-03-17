package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.*
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres.StockPresDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier.PharmaLastestSupplyProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import java.util.*

interface StockDocumentDetailRepository : JpaRepository<StockDocumentDetail, UUID> {


    @Query(
        """
        select
            psdd.id as id,
            psdd.psd_id as psdId,
            psdd.pharma_id as pharmaId,
            pharma.name as pharmaName,
            pharma.code as pharmaCode,
            psdd.batch_number as batchNumber,
            psdd.register_number as registerNumber,
            psdd.import_number as importNumber,
            psdd.unit_id as unitId,
            c.name as unitName,
            psdd.request_quantity as requestQuantity,
            psdd.quantity as quantity,
            psdd.price_purchase as purchasePrice,
            psdd.price_cost as costPrice,
            psdd.price_sell as sellPrice,
            psdd.total_payment as totalPayment,
            psdd.price_type_id as priceTypeId,
            c1.name as priceTypeName,
            psdd.vat_rate as vatRate,
            psdd.vat_value as vatValue,
            psdd.total_purchase_value as totalPurchaseValue,
            psdd.total_cost_value as totalCostValue,
            psdd.status as status,
            psdd.pharma_resource_id as pharmaResourceId,
            pr.name as pharmaResourceName,
            psdd.doc_ref as docReceiptId,
            psdd.doc_ref as docRef,
            psdd.description as description,
            psdd.is_active as isActive,
            psdd.is_deleted as isDeleted,
            
            psdd.price_purchase as pricePurchase,
            psdd.price_cost as priceCost,
            psdd.price_sell as priceSell,
            psdd.other_tax_rate as otherTaxRate,
            psdd.other_tax_value as otherTaxValue,
            psdd.expire_date as expireDate,
            psdd.stock_amount as stockAmount,
            psdd.doc_receipt_id as docReceiptId,
            psdd.pres_detail_id as presDetailId,
            pharma.pharma_group as pharmaGroupId
        from hms.pharma_stock_document_detail psdd
                 left join system.sys_pharma pharma
                           on psdd.pharma_id = pharma.id and pharma.is_active = true and pharma.is_deleted = false
                 left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
                 left join system.sys_category c1
                           on psdd.price_type_id = c1.id and c1.is_active = true and c1.is_deleted = false
                 left join hms.pharma_resource pr
                           on psdd.pharma_resource_id = pr.id and pr.is_active = true and pr.is_deleted = false
        where (coalesce(:#{#search.stockDocumentId},null) is null or psdd.psd_id = :#{#search.stockDocumentId} )
        and psdd.is_active = true and psdd.is_deleted = false
    """,
        nativeQuery = true
    )
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): Page<StockDocumentDetailProjection>


    fun findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id: UUID): StockDocumentDetail?

    @Query(
        """
        select coalesce(sum(coalesce(sdd.quantity,0) ),0) 
        from StockDocumentDetail sdd
        where sdd.psdId = :psdId and sdd.pharmaId = :pharmaId
        and sdd.isActive = true and sdd.isDeleted = false
    """
    )
    fun getNumBookingByPsdIdAndPharmaId(psdId: UUID, pharmaId: UUID): Double

    fun findByPharmaIdAndPsdIdAndIsActiveTrueAndIsDeletedFalse(
        pharmaId: UUID,
        psdId: UUID
    ): MutableList<StockDocumentDetail>


    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName
        from hms.pharma_stock_document_detail psdd 
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockIssueDetailItemByPsdId(psdId: UUID): List<StockIssueDetailItemProjection>

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               ssq.expire_date as expireDate,
               ssq.quantity as stockAmount,
               psdd.doc_receipt_id as docReceiptId
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join hms.storage_stock_quantity ssq on psdd.pharma_id = ssq.pharma_id and psd.storage_out_id = ssq.storage_id and psdd.batch_number = ssq.batch_number
        where psdd.psd_id = :psdId
        and psdd.is_deleted = false and psdd.is_active = true
    """, nativeQuery = true
    )
    fun getStockTransferDetailItemByPsdId(psdId: UUID): List<StockTransferDetailItemProjection>

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               psdd.quantity * psdd.price_cost as totalCostPrice,
               reason.name as reasonName
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category reason on reason.id = psdd.reason and reason.is_active = true and reason.is_deleted = false
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockDrugDisposalItemByPsdId(psdId: UUID): List<StockDrugDisposalItemProjection>

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               reason.name as reasonName
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_category reason on psdd.reason = reason.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockClearanceItemByPsdId(psdId: UUID): List<StockClearanceItemProjection>

    @Query(
        """
        select psdd.id,
            psdd.batch_number as batchNumber,
            psdd.register_number as registerNumber,
            psdd.import_number as importNumber,
            psdd.unit_id as unitId,
            psdd.price_sell as priceSell,
            psdd.vat_rate as vatRate,
            psdd.vat_value as vatValue,
            psdd.total_payment as totalPayment,
           psdd.quantity as returnQuantity,
           psddOri.quantity as quantity,
           c.name as unitName,
           p.name as pharmaName,
           p.code as pharmaCode,
           p.id as pharmaId
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join hms.pharma_stock_document_detail psddOri on psddOri.psd_id = psd.stock_document_ref and psddOri.is_active = true and psddOri.is_deleted = false
                and psddOri.pharma_id = psdd.pharma_id and psddOri.batch_number = psdd.batch_number
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockReturnDetailItemByPsdId(psdId: UUID): List<StockReturnItemProjection>

    @Query(
        """
        select psdd.id,
            psdd.batch_number as batchNumber,
            psdd.register_number as registerNumber,
            psdd.import_number as importNumber,
            psdd.unit_id as unitId,
            psdd.price_sell as priceSell,
            psdd.price_cost as priceCost,
            psdd.price_purchase as pricePurchase,
            psdd.vat_rate as vatRate,
            psdd.vat_value as vatValue,
            psdd.total_payment as totalPayment,
            psdd.quantity as quantity,
            psdd.request_quantity as requestQuantity,
            psdd.price_type_id as priceTypeId,
            psdd.expire_date as expireDate,
            psdd.other_tax_rate as otherTaxRate,
            psdd.other_tax_value as otherTaxValue,
           c.name as unitName,
           p.name as pharmaName,
           p.code as pharmaCode,
           p.id as pharmaId,
           priceType.name as priceTypeName,
           psdd.total_cost_value as totalCostValue,
           psdd.total_purchase_value as totalPurchaseValue
           
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_deleted = false
            left join system.sys_category priceType on psdd.price_type_id = priceType.id and p.is_deleted = false
        where psdd.psd_id = :psdId and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockSupplierDetailItemByPsdId(psdId: UUID): List<StockSupplierDetailItemProjection>
    fun findAllByPsdIdAndIsDeleted(psdId: UUID, isDeleted: Boolean = false): List<StockDocumentDetail>

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               p.code as pharmaCode
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockConsumptionDetailItemByPsdId(psdId: UUID): List<StockConsumptionItemProjection>


    fun findByPsdIdAndPharmaIdAndIsDeletedAndIsActive(
        psdId: UUID,
        pharmaId: UUID,
        isDeleted: Boolean = false,
        isActive: Boolean = true,
    ): List<StockDocumentDetail>

    fun findAllByPresDetailIdAndIsDeleted(
        presDetailId: UUID,
        isDeleted: Boolean = false,
    ): MutableList<StockDocumentDetail>

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               ssq.expire_date as expireDate,
               ssq.quantity as stockAmount
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join hms.storage_stock_quantity ssq on psdd.pharma_id = ssq.pharma_id and psd.storage_out_id = ssq.storage_id and psdd.batch_number = ssq.batch_number
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockTransferSiteDetailItemByPsdId(psdId: UUID): List<StockTransferSiteDetailItemProjection>

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               p.code as pharmaCode,
               psdd.batch_number as batchNumber,
               psdd.quantity as quantity,
               psdd.expire_date as expireDate
               
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockInventoryCheckItemByPsdId(psdId: UUID): List<StockInventoryCheckItemProjection>


    fun findByPsdIdAndIsDeletedFalseAndIsActiveTrue(psdId: UUID): List<StockDocumentDetail>

    @Query(
        """
        select
            p.name as pharmaName,
            sdd.pharma_id as pharmaId,
           c.name as unitName,
           sum(sdp.quantity) as quantity,
           max(sdd.pre_quantity) as preQuantity,
           string_agg(sdp.guide_user_text,', ') as guideUserText,
           string_agg(sdp.note,', ') as note
        from hms.pharma_stock_document sd
                 join hms.pharma_stock_document_detail sdd on sd.id = sdd.psd_id and sdd.is_deleted = false and sdd.is_active = true
                 join hms.pharma_stock_document_patient sdp on sdp.psd_detail_id = sdd.id and sdd.is_deleted = false and sdd.is_active = true
                 left join system.sys_pharma p on p.id = sdp.pharma_id and p.is_deleted = false and p.is_active = true
                 left join system.sys_category c on p.unit_use_id = c.id and c.is_deleted = false and c.is_active = true
        where sd.is_active = true
          and sd.is_deleted = false
          and sd.id = :psdId
        group by sdd.pharma_id,p.id,c.id
    """, nativeQuery = true
    )
    fun getSummaryDetailByPsdId(psdId: UUID): List<StockPresDetailItemProjection>


    @Query(
        """
        select  psd.supplier_id as latestSupplier,
                suppier.name as latestSupplierName,
                psdd.price_cost as latestPrice ,
                psdd.total_cost_value as subjunctiveAmount
        from hms.pharma_stock_document_detail psdd
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_deleted = false and psd.is_active = true
            left join system.sys_supplier_general suppier on psd.supplier_id = suppier.id and suppier.is_deleted = false and suppier.is_active = true
        where psdd.pharma_id = :pharmaId
        and psd.purpose_id = :purposeId
        order by psd.date desc
        limit 1
    """, nativeQuery = true
    )
    fun getPharmaLatestSupply(pharmaId: UUID, purposeId: UUID): PharmaLastestSupplyProjection?

    @Query(
        """
        select sdd
        from StockDocumentDetail sdd
            left join StockDocument sd on sdd.psdId = sd.id and sd.isActive = true and sd.isDeleted = false
        where sdd.isDeleted = false and sdd.isActive = true
        and sdd.psdId = :psdId and sdd.batchNumber = :batchNumber and sdd.pharmaId = :pharmaId
    """
    )
    fun findByPsdIdAndBatchNumberAndPharmaId(
        psdId: UUID,
        batchNumber: String,
        pharmaId: UUID,
    ): StockDocumentDetail

    fun findByPharmaIdAndPsdIdAndBatchNumberAndIsDeletedFalseAndIsActiveTrue(
        pharmaId: UUID,
        psdId: UUID,
        batchNumber: String
    ): StockDocumentDetail?
}