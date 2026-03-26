package vn.vietlife.reportservice.pharma.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.pharma.dto.projection.*
import java.util.*

interface StockReportRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
        select sd.*,
           storageIn.name as storageInName,
           storageOut.name as storageOutName,
            pharmaType.name as pharmaTypeName,
            purpose.name as purposeName
        from  hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
            left join system.sys_pharma_type pharmaType
                on sd.pharma_type_id = pharmaType.id and pharmaType.is_active = true and pharmaType.is_deleted = false
            left join system.sys_category purpose
                on sd.purpose_id = purpose.id and purpose.is_deleted = false and purpose.is_active = true
            where sd.id = :id
    """, nativeQuery = true
    )
    fun findByIdGeneral(id: UUID): StockDocumentBaseProjection

    @Query(
        """
        with total as (
            select sdd.psd_id as stockDocumentId,
                sum(coalesce(total_cost_value, 0)) as totalCostValue,
                sum(coalesce(vat_value, 0)) as totalVatValue,
                sum(coalesce(total_payment, 0)) as totalPaymentValue,
                count(distinct sdd.pharma_id) as totalDistinctItem,
                count(1) as totalItem
            from  hms.pharma_stock_document_detail sdd
            where sdd.psd_id = :stockDocumentId
            and sdd.is_deleted = false
            group by sdd.psd_id
        )    
        select  psd.*,
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                supGeneral.name as supplierName,
                supGeneral.code as supplierCode,
                total.totalDistinctItem as totalDistinctItem,
                total.totalCostValue as totalCostValue,
                total.totalVatValue as totalVatValue,
                total.totalPaymentValue as totalPaymentValue,
                total.totalItem as totalItem
        from hms.pharma_stock_document psd
        left join system.sys_supplier_general supGeneral on psd.supplier_id = supGeneral.id
        left join system.sys_supplier_contact supContact on supGeneral.id = supContact.supplier_id
        left join system.sys_category currency on currency.id = psd.currency_id
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        left join total on total.stockDocumentId = psd.id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockSupplierGeneral(stockDocumentId: UUID): StockSupplierProjection

    @Query(
        """
        select
            psdd.*,
           c.name as unitName,
           p.name as pharmaName,
           p.code as pharmaCode,
           manufacturer.name as manufacturerName,
           country.name as countryName,
           p.packaging as packagingName,
           dosageForm.name as dosageFormName,
           p.register_number as registerNumber,
        reason.name as reasonName,
        '' as note
        from hms.pharma_stock_document_detail psdd
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_category manufacturer on p.manufacturer = manufacturer.id and manufacturer.is_deleted = false
            left join system.sys_category country on p.country = country.id and country.is_deleted = false
            left join system.sys_category dosageForm on p.dosage_forms_id = dosageForm.id and dosageForm.is_deleted = false
            left join system.sys_category reason on reason.id = psdd.reason and reason.is_deleted = false
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockSupplierDetails(stockDocumentId: UUID): List<StockSupplierItemProjection>

    @Query(
        """
        with total as (
            select sdd.psd_id as stockDocumentId,
                sum(coalesce(total_cost_value, 0)) as totalCostValue,
                count(distinct sdd.pharma_id) as totalDistinctItem,
                count(1) as totalItem
            from  hms.pharma_stock_document_detail sdd
            where sdd.psd_id = :stockDocumentId
            and sdd.is_deleted = false
            group by sdd.psd_id
        )    
        select  psd.*,
                psd.code as stockDocumentCode,
                storageOut.name as storageOutName,
                (select string_agg(sc.employee,'; ')
                    from hms.stock_council sc 
                    where sc.psd_id = :stockDocumentId
                ) as members,
                '' as chairman,
                '' as secretary,
                total.totalDistinctItem as totalDistinctItem,
                total.totalCostValue as totalCostValue,
                total.totalItem as totalItem
        from hms.pharma_stock_document psd
        left join system.sys_storage storageOut on storageOut.id = psd.storage_in_id 
        left join system.sys_storage storageInReceive on storageInReceive.id = psd.storage_in_id
        left join total on total.stockDocumentId = psd.id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockDisposalGeneral(stockDocumentId: UUID): StockDisposalProjection

    @Query(
        """
        select
            psdd.*,
           c.name as unitName,
           p.name as pharmaName,
           p.code as pharmaCode,
           manufacturer.name as manufacturerName,
           country.name as countryName,
           p.packaging as packagingName,
           dosageForm.name as dosageFormName,
           p.register_number as registerNumber,
            reason.name as reasonName
        from hms.pharma_stock_document_detail psdd
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_category manufacturer on p.manufacturer = manufacturer.id and manufacturer.is_deleted = false
            left join system.sys_category country on p.country = country.id and country.is_deleted = false
            left join system.sys_category dosageForm on p.dosage_forms_id = dosageForm.id and dosageForm.is_deleted = false
            left join system.sys_category reason on reason.id = psdd.reason and reason.is_deleted = false
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockDisposalDetails(stockDocumentId: UUID): List<StockDisposalItemProjection>


    @Query(
        """
        with total as (
            select sdd.psd_id as stockDocumentId,
                sum(coalesce(total_cost_value, 0)) as totalCostValue,
                sum(coalesce(total_payment, 0)) as totalPaymentValue,
                count(distinct sdd.pharma_id) as totalDistinctItem,
                count(1) as totalItem
            from  hms.pharma_stock_document_detail sdd
            where sdd.psd_id = :stockDocumentId
            and sdd.is_deleted = false
            group by sdd.psd_id
        )
        select  psd.*,
                psd.code as stockDocumentCode,
                storageIn.name as storageInName,
                storageOut.code as storageOutName,
                total.totalDistinctItem as totalDistinctItem,
                total.totalCostValue as totalCostValue,
                total.totalItem as totalItem,
                total.totalPaymentValue as totalPaymentValue
        from hms.pharma_stock_document psd
        left join system.sys_storage storageIn on storageIn.id = psd.storage_in_id
        left join system.sys_storage storageOut on storageOut.id = psd.storage_out_id
        left join total on total.stockDocumentId = psd.id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockTransferGeneral(stockDocumentId: UUID): StockTransferProjection

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               p.code as pharmaCode,
               manufacturer.name as manufacturerName,
               country.name as countryName,
               p.packaging as packagingName,
               dosageForm.name as dosageFormName,
               p.register_number as registerNumber
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_category manufacturer on p.manufacturer = manufacturer.id and manufacturer.is_deleted = false
            left join system.sys_category country on p.country = country.id and country.is_deleted = false
            left join system.sys_category dosageForm on p.dosage_forms_id = dosageForm.id and dosageForm.is_deleted = false
        where psdd.psd_id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockTransferDetails(stockDocumentId: UUID): List<StockTransferItemProjection>


    @Query(
        """
        with total as (
            select sdd.psd_id as stockDocumentId,
                sum(coalesce(total_cost_value, 0)) as totalCostValue,
                sum(coalesce(total_payment, 0)) as totalPaymentValue,
                count(distinct sdd.pharma_id) as totalDistinctItem,
                count(1) as totalItem
            from  hms.pharma_stock_document_detail sdd
            where sdd.psd_id = :stockDocumentId
            and sdd.is_deleted = false
            group by sdd.psd_id
        )
        select  psd.*,
                psd.code as stockDocumentCode,
                storageOut.name as storageOutName,
                '' as unitPurchaseName,
                '' as contractNumber,
                '' as unitPhoneNumber,
                '' as unitAddress,
                '' as approverName,
                '' as createdByName,
                '' as reason,
                total.totalDistinctItem as totalDistinctItem,
                total.totalCostValue as totalCostValue,
                total.totalItem as totalItem,
                total.totalPaymentValue as totalPaymentValue
        from hms.pharma_stock_document psd
        left join system.sys_storage storageOut on storageOut.id = psd.storage_out_id
        left join total on total.stockDocumentId = psd.id
        where psd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockClearanceGeneral(stockDocumentId: UUID): StockClearanceProjection

    @Query(
        """
       select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               p.code as pharmaCode,
               manufacturer.name as manufacturerName,
               country.name as countryName,
               p.packaging as packagingName,
               dosageForm.name as dosageFormName,
               p.register_number as registerNumber
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_category manufacturer on p.manufacturer = manufacturer.id and manufacturer.is_deleted = false
            left join system.sys_category country on p.country = country.id and country.is_deleted = false
            left join system.sys_category dosageForm on p.dosage_forms_id = dosageForm.id and dosageForm.is_deleted = false
        where psdd.psd_id = :stockDocumentId
            
    """, nativeQuery = true
    )
    fun getStockClearanceDetails(stockDocumentId: UUID): List<StockClearanceItemProjection>


    @Query(
        """
        with total as (
            select sdd.psd_id as stockDocumentId,
                sum(coalesce(total_cost_value, 0)) as totalCostValue,
                count(distinct sdd.pharma_id) as totalDistinctItem,
                count(1) as totalItem
            from  hms.pharma_stock_document_detail sdd
            where sdd.psd_id = :stockDocumentId
            and sdd.is_deleted = false
            group by sdd.psd_id
        )
        select sd.*,
            sd.code as stockDocumentCode,
            storageOut.name as storageOutName,
            pharmaType.name as pharmaTypeName,
            purpose.name as purposeName,
            sd.delivery_person as deliveryPersonName,
            total.totalDistinctItem as totalDistinctItem,
            total.totalCostValue as totalCostValue,
            total.totalItem as totalItem
        from  hms.pharma_stock_document sd
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
            left join system.sys_pharma_type pharmaType
                on sd.pharma_type_id = pharmaType.id and pharmaType.is_active = true and pharmaType.is_deleted = false
            left join system.sys_category purpose
                on sd.purpose_id = purpose.id and purpose.is_deleted = false and purpose.is_active = true
            left join total on total.stockDocumentId = sd.id
        where sd.id = :stockDocumentId
    """, nativeQuery = true
    )
    fun getStockConsumptionGeneral(stockDocumentId: UUID): StockConsumptionProjection

    @Query(
        """
        select psdd.*,
               c.name as unitName,
               p.name as pharmaName,
               p.code as pharmaCode,
               manufacturer.name as manufacturerName,
               country.name as countryName,
               p.packaging as packagingName,
               dosageForm.name as dosageFormName,
               p.register_number as registerNumber
        from hms.pharma_stock_document_detail psdd 
            join hms.pharma_stock_document psd on psdd.psd_id = psd.id and psd.is_active = true and psd.is_deleted = false
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category c on psdd.unit_id = c.id and c.is_active = true and c.is_deleted = false
            left join system.sys_category manufacturer on p.manufacturer = manufacturer.id and manufacturer.is_deleted = false
            left join system.sys_category country on p.country = country.id and country.is_deleted = false
            left join system.sys_category dosageForm on p.dosage_forms_id = dosageForm.id and dosageForm.is_deleted = false
        where psdd.psd_id = :psdId
    """, nativeQuery = true
    )
    fun getStockConsumptionDetails(psdId: UUID): List<StockConsumptionItemProjection>


    @Query(
        """
            with total as (
            select sdd.stock_forecasting_id as stockDocumentId,
                sum(coalesce(null, 0)) as totalForecastValue,
                count(distinct sdd.pharma_id) as totalDistinctItem,
                sum(coalesce(null, 0)) as totalCostValue,
                count(1) as totalItem
            from  hms.stock_forecasting_detail sdd
            where sdd.stock_forecasting_id = :stockForecastId
            group by sdd.stock_forecasting_id
        )
        select 
            sf.id as id,
            sf.code as stockDocumentCode,
            sf.stock_period_id as stockPeriodId,
            ssp.value as stockPeriodValue,
            sf.date as date,
            sf.time as time,
            sf.purpose_id as purposeId,
            sf.storage_order as storageOrder,
            ss.name as storageOrderName,
            sf.employee_order as employeeOrder,
            se.full_name as employeeOrderName,
            sf.pharma_type as pharmaType,
            spt.name as pharmaTypeName,
            sf.status as status,
            sf.suggestion_date as suggestionDate,
            sf.approve_id as approveId,
            sf.approve_name as approveName,
            sf.approve_date as approveDate,
            sf.approve_time as approveTime,
            sf.note as note,
            sf.is_active as isActive,
            sf.is_deleted as isDeleted,
            sf.created_at as createdAt,
            sf.created_by as createdBy,
            total.totalDistinctItem as totalDistinctItem,
            total.totalCostValue as totalCostValue,
            total.totalForecastValue as totalForecastValue,
            total.totalItem as totalItem
        from hms.stock_forecasting sf
            left join system.sys_stock_period ssp on ssp.id = sf.stock_period_id
            left join system.sys_storage ss on ss.id = sf.storage_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_employee se on se.id = sf.employee_order and ss.is_deleted = false and ss.is_active = true
            left join system.sys_pharma_type spt on spt.id = sf.pharma_type and spt.is_deleted = false and ss.is_active = true
            left join total on total.stockDocumentId = sf.id
        where sf.is_deleted = false
        and sf.id = :stockForecastId
    """, nativeQuery = true
    )
    fun getStockForecastGeneral(stockForecastId: UUID): StockForecastProjection

    @Query(
        """
        select 
        sfd.id as id,
        sfd.stock_forecasting_id as stockForecastingId,
        sfd.pharma_id as pharmaId,
        sp.name as pharmaName,
        sfd.unit_id as unitId,
        unit.name as unitName,
        sfd.planning as planning,
        sfd.quantity as quantity,
        sfd.stock_amount as stockAmount,
        sfd.stock_base as stockBase,
        sfd.used_quantity as usedQuantity,
        sfd.quantity_approved as quantityApproved,
        sfd.created_at as createdAt,
        sfd.created_by as createdBy,
        sfd.last_updated_at as lastUpdatedAt,
        sfd.last_updated_by as lastUpdatedBy
        from hms.stock_forecasting_detail sfd
            left join system.sys_pharma sp on sfd.pharma_id = sp.id and sp.is_deleted = false
            left join system.sys_category unit on sfd.unit_id = unit.id and unit.is_deleted = false
        where sfd.stock_forecasting_id = :psdId
    """, nativeQuery = true
    )
    fun getStockForecastDetails(psdId: UUID): List<StockForecastItemProjection>


    @Query(
        """
        select 
            fp.fee_number as feeNumber,
            fp.id as feeId,
            p.code as patientCode,
            r.code as registerCode,
            p.full_name as patientName,
            gender.name as patientGender,
            p.full_address as patientAddress,
            EXTRACT(YEAR FROM AGE(CURRENT_DATE, p.date_of_birth)) as  patientAge,
            coalesce(fp.fee_payment_total,0) as paymentTotal,
            coalesce(fp.fee_payment_vat,0) as paymentVAT,
            coalesce(fp.fee_discount,0) as discount,
            coalesce(fp.fee_payment,0) as payment,
            fp.fee_payment_date as paymentDate,
            e.full_name as paymentEmp
        from hms.fee_pharma fp 
            left join hms.register r on fp.register_id = r.id and r.is_deleted = false
            left join hms.patient p on fp.pid = p.id and p.is_deleted = false
            left join system.sys_employee e on e.id = fp.fee_payment_emp and e.is_deleted = false
            left join system.sys_category gender on gender.id = p.gender and gender.is_deleted = false
            left join hms.fee_pharma_stock_doc fpsd on fp.id = fpsd.fee_id 
        where fpsd.stock_doc_id in (:stockDocIds)
    """, nativeQuery = true
    )
    fun getStockPresFeeGeneral(stockDocIds: List<UUID>): StockPresFeeProjection

    @Query(
        """
        select p.name as pharmaName,
               fpd.quantity as quantity,
               fpd.fee_price_base as priceBase,
               fpd.fee_total_revenue as totalRevenue
        from hms.fee_pharma_detail fpd
            left join system.sys_pharma p on fpd.pharma_id = p.id and p.is_deleted = false
        where fpd.fee_id = :feeId
    """, nativeQuery = true
    )
    fun getStockPresFeeDetails(feeId: UUID): List<StockPresFeeItemProjection>

    @Query(
        """
        select 
              psd.code as  stockDocumentCode,
              psd.num as stockDocumentNum,
              ss.name as  storageOutName,
              psd.date as  date,
              r.code as  registerCode,
              psd.customer_name as  patientName,
             EXTRACT(YEAR FROM AGE(CURRENT_DATE, psd.customer_dob)) as  patientAge,
              psd.customer_fulladd as  patientAddress,
              (
                select coalesce(sum(t.total_payment),0)
                from hms.pharma_stock_document_detail t
                where t.psd_id = :psdId
                and t.is_deleted = false
              ) as  totalFinalPayment,
              purpose.name as purposeName,
              '' as storageName
              
        from hms.pharma_stock_document psd
            left join hms.patient p on psd.patient_id = p.id and p.is_deleted = false
            left join system.sys_storage ss on psd.storage_out_id = ss.id and ss.is_deleted = false
            left join hms.register r on psd.register_id = r.id and r.is_deleted = false
            left join system.sys_category purpose on psd.purpose_id = purpose.id and purpose.is_deleted = false
        where psd.id = :psdId
    """, nativeQuery = true
    )
    fun getStockPresGeneral(psdId: UUID): StockPresProjection

    @Query(
        """
        select sp.name as pharmaName,
               sp.strength as strength,
               unit.name as unit,
               psdd.price_sell as priceSell,
               psdd.quantity as quantity,
               psdd.vat_value as vatValue,
               psdd.total_payment as totalPayment
        from hms.pharma_stock_document_detail psdd
            left join system.sys_pharma sp on psdd.pharma_id = sp.id and sp.is_deleted = false
            left join system.sys_category unit on psdd.unit_id = unit.id and unit.is_deleted = false
        where psdd.psd_id = :stockDocumentId
        and psdd.is_deleted = false
    """, nativeQuery = true
    )
    fun getStockPresDetails(stockDocumentId: UUID): List<StockPresItemProjection>


}