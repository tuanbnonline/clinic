package vn.vietlife.reportservice.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.pharma.dto.projection.StockDocumentDetailBaseProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockSupplierProjection
import java.util.*

interface StockReportRepository : JpaRepository<PrintReportEntity, UUID> {
    @Query(
        """
        select  
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                '0913095115 ' as phoneNumber,
                'PKĐK Vietlife 266 Lê Thanh Nghị, Phường Bạch Mai, Hà Nội' as storageInAddress,
                supGeneral.name as supplierName,
                supGeneral.org_full_address as supplierAddress,
                supContact.contact_phone as supplierPhoneNumber,
                storageInReceive.name as storageIn,
                currency.name as currency,
                psd.goods_receiver as receiverName,
                coalesce(psd.vat_value,0) as totalVatValue,
                psd.payment_value as totalPayment,
                psd.value as totalCostValue
        from hms.pharma_stock_document psd
        left join system.sys_supplier_general supGeneral on psd.supplier_id = supGeneral.id
        left join system.sys_supplier_contact supContact on supGeneral.id = supContact.supplier_id
        left join system.sys_category currency on currency.id = psd.currency_id
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockSupplierGeneral(stockDocumentId: UUID): StockSupplierProjection

    @Query(
        """
        select p.name as pharmaName,
            unit.name as unitName,
            psdd.quantity as quantity,
            psdd.price_cost as price,
            psdd.vat_value as vatValue,
            psdd.total_cost_value as totalCostValue,
            psdd.description as description
        from hms.pharma_stock_document_detail psdd
        left join system.sys_pharma p on psdd.pharma_id = p.id 
        left join system.sys_category unit on unit.id = psdd.unit_id
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockSupplierDetails(stockDocumentId: UUID): List<StockDocumentDetailBaseProjection>

    @Query(
        """
        select  
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                '0913095115 ' as phoneNumber,
                'PKĐK Vietlife 266 Lê Thanh Nghị, Phường Bạch Mai, Hà Nội' as storageInAddress,
                supGeneral.name as supplierName,
                supGeneral.org_full_address as supplierAddress,
                supContact.contact_phone as supplierPhoneNumber,
                storageInReceive.name as storageIn,
                currency.name as currency,
                psd.goods_receiver as receiverName,
                coalesce(psd.vat_value,0) as totalVatValue,
                psd.payment_value as totalPayment,
                psd.value as totalCostValue
        from hms.pharma_stock_document psd
        left join system.sys_supplier_general supGeneral on psd.supplier_id = supGeneral.id
        left join system.sys_supplier_contact supContact on supGeneral.id = supContact.supplier_id
        left join system.sys_category currency on currency.id = psd.currency_id
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockDisposalGeneral(stockDocumentId: UUID): StockSupplierProjection

    @Query(
        """
        select p.name as pharmaName,
            unit.name as unitName,
            psdd.quantity as quantity,
            psdd.price_cost as price,
            psdd.vat_value as vatValue,
            psdd.total_cost_value as totalCostValue,
            psdd.description as description
        from hms.pharma_stock_document_detail psdd
        left join system.sys_pharma p on psdd.pharma_id = p.id 
        left join system.sys_category unit on unit.id = psdd.unit_id
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockDisposalDetails(stockDocumentId: UUID): List<StockDocumentDetailBaseProjection>


    @Query(
        """
        select  
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                '0913095115 ' as phoneNumber,
                'PKĐK Vietlife 266 Lê Thanh Nghị, Phường Bạch Mai, Hà Nội' as storageInAddress,
                supGeneral.name as supplierName,
                supGeneral.org_full_address as supplierAddress,
                supContact.contact_phone as supplierPhoneNumber,
                storageInReceive.name as storageIn,
                currency.name as currency,
                psd.goods_receiver as receiverName,
                coalesce(psd.vat_value,0) as totalVatValue,
                psd.payment_value as totalPayment,
                psd.value as totalCostValue
        from hms.pharma_stock_document psd
        left join system.sys_supplier_general supGeneral on psd.supplier_id = supGeneral.id
        left join system.sys_supplier_contact supContact on supGeneral.id = supContact.supplier_id
        left join system.sys_category currency on currency.id = psd.currency_id
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockTransferGeneral(stockDocumentId: UUID): StockSupplierProjection

    @Query(
        """
        select p.name as pharmaName,
            unit.name as unitName,
            psdd.quantity as quantity,
            psdd.price_cost as price,
            psdd.vat_value as vatValue,
            psdd.total_cost_value as totalCostValue,
            psdd.description as description
        from hms.pharma_stock_document_detail psdd
        left join system.sys_pharma p on psdd.pharma_id = p.id 
        left join system.sys_category unit on unit.id = psdd.unit_id
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockTransferDetails(stockDocumentId: UUID): List<StockDocumentDetailBaseProjection>


    @Query(
        """
        select  
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                '0913095115 ' as phoneNumber,
                'PKĐK Vietlife 266 Lê Thanh Nghị, Phường Bạch Mai, Hà Nội' as storageInAddress,
                supGeneral.name as supplierName,
                supGeneral.org_full_address as supplierAddress,
                supContact.contact_phone as supplierPhoneNumber,
                storageInReceive.name as storageIn,
                currency.name as currency,
                psd.goods_receiver as receiverName,
                coalesce(psd.vat_value,0) as totalVatValue,
                psd.payment_value as totalPayment,
                psd.value as totalCostValue
        from hms.pharma_stock_document psd
        left join system.sys_supplier_general supGeneral on psd.supplier_id = supGeneral.id
        left join system.sys_supplier_contact supContact on supGeneral.id = supContact.supplier_id
        left join system.sys_category currency on currency.id = psd.currency_id
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockClearanceGeneral(stockDocumentId: UUID): StockSupplierProjection

    @Query(
        """
        select p.name as pharmaName,
            unit.name as unitName,
            psdd.quantity as quantity,
            psdd.price_cost as price,
            psdd.vat_value as vatValue,
            psdd.total_cost_value as totalCostValue,
            psdd.description as description
        from hms.pharma_stock_document_detail psdd
        left join system.sys_pharma p on psdd.pharma_id = p.id 
        left join system.sys_category unit on unit.id = psdd.unit_id
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockClearanceDetails(stockDocumentId: UUID): List<StockDocumentDetailBaseProjection>


    @Query(
        """
        select  
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                '0913095115 ' as phoneNumber,
                'PKĐK Vietlife 266 Lê Thanh Nghị, Phường Bạch Mai, Hà Nội' as storageInAddress,
                supGeneral.name as supplierName,
                supGeneral.org_full_address as supplierAddress,
                supContact.contact_phone as supplierPhoneNumber,
                storageInReceive.name as storageIn,
                currency.name as currency,
                psd.goods_receiver as receiverName,
                coalesce(psd.vat_value,0) as totalVatValue,
                psd.payment_value as totalPayment,
                psd.value as totalCostValue
        from hms.pharma_stock_document psd
        left join system.sys_supplier_general supGeneral on psd.supplier_id = supGeneral.id
        left join system.sys_supplier_contact supContact on supGeneral.id = supContact.supplier_id
        left join system.sys_category currency on currency.id = psd.currency_id
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockConsumptionGeneral(stockDocumentId: UUID): StockSupplierProjection

    @Query(
        """
        select p.name as pharmaName,
            unit.name as unitName,
            psdd.quantity as quantity,
            psdd.price_cost as price,
            psdd.vat_value as vatValue,
            psdd.total_cost_value as totalCostValue,
            psdd.description as description
        from hms.pharma_stock_document_detail psdd
        left join system.sys_pharma p on psdd.pharma_id = p.id 
        left join system.sys_category unit on unit.id = psdd.unit_id
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockConsumptionDetails(stockDocumentId: UUID): List<StockDocumentDetailBaseProjection>

}