package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockclearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockconsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockdrugdisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockinventorycheck.SearchStockInventoryCheckRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.GetDetailPatientStockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.SearchStockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockreturn.SearchStockReturnRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.SearchStockTransferOtherSite
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.SearchStockTransferSiteRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage.SearchStockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.LackPharmaProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocPurposeProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue.CalculateStockWastageProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue.DetailPatientStockWastageProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

interface StockDocumentRepository : JpaRepository<StockDocument, UUID> {

    @Query(
        """
        select sd.*,c2.name as storageInName
        from hms.pharma_stock_document sd
            left join system.sys_category c
                  on c.id = sd.purpose_id and c.is_active = true and c.is_deleted = false
            left join system.sys_storage c2
                on c2.id = sd.storage_in_id and c2.is_active = true and c2.is_deleted = false
        where (coalesce(:#{#search.stockDocPurpose},null) is null or c.code = :#{#search.stockDocPurpose.code})
        and  (coalesce(:#{#search.keyword},null) is null or lower(sd.code) like concat('%',lower(:#{#search.keyword}),'%' ) )
        and  (coalesce(:#{#search.isActive},null) is null or sd.is_active = :#{#search.isActive} )
        and  (coalesce(:#{#search.customerId},null) is null or sd.customer_id = :#{#search.customerId} )
        and sd.is_deleted = false
        order by sd.date desc
    """, nativeQuery = true
    )
    fun search(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        select c.id,c.code,c.name
        from system.sys_category c
            join system.sys_group_category gc on c.group_id = gc.id and gc.code = :groupCode
        where c.code in (:codes)
    """, nativeQuery = true
    )
    fun getPurposeOptionsByCodes(codes: List<String>, groupCode: String): List<StockDocPurposeProjection>


    fun findFirstByIdAndIsDeletedFalse(id: UUID): StockDocument?

    @Query(
        """
        select c.id
        from system.sys_category c
                 join system.sys_group_category gc on gc.id = c.group_id
        where gc.code = :purposeGroupCode
          and c.code = :purposeCode
          and c.is_deleted = false and gc.is_deleted = false
        limit 1
    """, nativeQuery = true
    )
    fun getPurposeIdByCode(
        purposeCode: String,
        purposeGroupCode: String = CategoryGroupCode.STOCK_DOC_PURPOSE.code,
    ): UUID?

    @Query(
        """
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName,
               (select count(distinct sdd.pharma_id) 
                    from hms.pharma_stock_document_detail sdd
                    where sdd.is_deleted = false and sdd.is_active = true
                    and sdd.psd_id = sd.id
                ) as numberOfGoods,
                coalesce(ref.code,ref2.code) as stockDocumentRefCode
        from hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
            left join hms.pharma_stock_document ref on sd.stock_document_ref = ref.id and ref.is_deleted = false
            left join hms.stock_forecasting ref2 on sd.stock_document_ref = ref2.id and ref2.is_deleted = false 
        where 1=1
        and  (coalesce(:#{#search.storageInId},null) is null or sd.storage_in_id = :#{#search.storageInId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_in_id in (:#{#search.storageInIds}) or sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' ))
        and  (coalesce(:#{#search.siteId},null) is null or sd.site_id = :#{#search.siteId} )
        and sd.is_deleted = false
        and sd.purpose_id = :#{#search.purposeId}
    """, countQuery = """
        select count(1)
        from hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
            left join hms.pharma_stock_document ref on sd.stock_document_ref = ref.id and ref.is_deleted = false
            left join hms.stock_forecasting ref2 on sd.stock_document_ref = ref2.id and ref2.is_deleted = false 
        where 1=1
        and  (coalesce(:#{#search.storageInId},null) is null or sd.storage_in_id = :#{#search.storageInId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_in_id in (:#{#search.storageInIds}) or sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' ))
        and  (coalesce(:#{#search.siteId},null) is null or sd.site_id = :#{#search.siteId} )
        and sd.is_deleted = false
        and sd.purpose_id = :#{#search.purposeId}
    """, nativeQuery = true
    )
    fun searchStockTransfer(search: SearchStockTransferRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName,
               (select count(distinct sdd.pharma_id) 
                    from hms.pharma_stock_document_detail sdd
                    where sdd.is_deleted = false and sdd.is_active = true
                    and sdd.psd_id = sd.id
                ) as numberOfGoods,
                docRef.code as stockDocumentRefCode
        from hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
            left join hms.pharma_stock_document docRef
                on sd.stock_document_ref = docRef.id and docRef.is_active = true and docRef.is_deleted = false
        where 1=1
        and  (coalesce(:#{#search.storageInId},null) is null or sd.storage_in_id = :#{#search.storageInId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_in_id in (:#{#search.storageInIds}) or sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.is_deleted = false
        and sd.purpose_id = :#{#search.purposeId}
    """, nativeQuery = true
    )
    fun searchStockTransferSite(
        search: SearchStockTransferSiteRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection>

    @Query(
        """
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName
        from hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
        where sd.purpose_id in (:purposeIds)
        and  (coalesce(:#{#search.storageInId},null) is null or sd.storage_in_id = :#{#search.storageInId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_in_id in (:#{#search.storageInIds}) or sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.is_deleted = false
        and sd.site_id = :#{#search.siteId}
    """, nativeQuery = true
    )
    fun searchStockIssue(
        search: SearchStockIssueRequest,
        purposeIds: List<UUID>,
        pageable: Pageable,
    ): Page<StockDocumentProjection>


    @Query(
        """
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName,
               (select sum(coalesce(psdd.price_cost * psdd.quantity,0)) 
                from hms.pharma_stock_document_detail psdd
                where psdd.psd_id = sd.id and psdd.is_deleted = false
               ) as totalCostPrice
        from hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
        where (coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.is_deleted = false
        and sd.site_id = :#{#search.siteId}
        
    """,
        countQuery = """
        select count(1)
        from hms.pharma_stock_document sd
        where (coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status =cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.is_deleted = false
        and sd.site_id = :#{#search.siteId}
    """,
        nativeQuery = true
    )
    fun searchStockDrugDisposal(
        search: SearchStockDrugDisposalRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection>


    @Query(
        """
        select sd.*,
           storageIn.name as storageInName,
           storageOut.name as storageOutName,
            pharmaType.name as pharmaTypeName,
            docRef.id as stockDocumentRef,
            docRef.code as stockDocumentRefCode,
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
            left join hms.pharma_stock_document docRef on docRef.id = sd.stock_document_ref and docRef.is_deleted = false
            where sd.id = :id
    """, nativeQuery = true
    )
    fun findByIdDetail(id: UUID): StockDocumentProjection

    @Query(
        """
        with detail_agg as (
            select
                psd_id,
                sum(coalesce(total_cost_value, 0)) as totalCostValue,
                sum(coalesce(total_payment, 0)) as totalPayment
            from  hms.pharma_stock_document_detail
            where is_deleted = false
            group by psd_id
        )
            
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName,
               coalesce(da.totalCostValue, 0) AS totalCostValue,
               coalesce(da.totalPayment, 0) AS totalPayment
        from  hms.pharma_stock_document sd
            left join detail_agg da on da.psd_id = sd.id
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
        where (coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.is_deleted = false
        and sd.site_id = :#{#search.siteId}
        
    """,
        countQuery = """
        select count(1)
        from  hms.pharma_stock_document sd
        where (coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (sd.storage_out_id in (:#{#search.storageOutIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.is_deleted = false
        and sd.site_id = :#{#search.siteId}
    """,
        nativeQuery = true
    )
    fun searchStockClearance(search: SearchStockClearanceRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName,
               (select count(distinct sdd.pharma_id) 
                    from hms.pharma_stock_document_detail sdd
                    where sdd.is_deleted = false and sdd.is_active = true
                    and sdd.psd_id = sd.id
                    and sdd.pharma_id is not null
                ) as numberOfGoods
        from  hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
        where (coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (coalesce(:#{#search.storageInId},null) is null or sd.storage_in_id = :#{#search.storageInId} )
        and  (sd.storage_out_id in (:#{#search.storageOutIds}) or sd.storage_in_id in (:#{#search.storageInIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.site_id = :#{#search.siteId}
        and sd.is_deleted = false
        
    """,
        countQuery = """
        select count(1)
        from  hms.pharma_stock_document sd
        where (coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and  (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and  (coalesce(:#{#search.storageInId},null) is null or sd.storage_in_id = :#{#search.storageInId} )
        and  (sd.storage_out_id in (:#{#search.storageOutIds}) or sd.storage_in_id in (:#{#search.storageInIds}))
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.code},null) is null or lower(sd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and sd.site_id = :#{#search.siteId}
        and sd.is_deleted = false
        
    """,
        nativeQuery = true
    )
    fun searchStockReturn(search: SearchStockReturnRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        select sd.*
        from  hms.pharma_stock_document sd
        where sd.is_deleted = false and sd.is_active=true
        and (coalesce(:stockNum,null) is null or sd.num = :stockNum)
        and sd.purpose_id in (:purposeIds)
    """, nativeQuery = true
    )
    fun getAvailableStockReturn(stockNum: String?, purposeIds: List<UUID>): List<StockDocumentProjection>

    @Query(
        """
        select sd.*,
               storageIn.name as storageInName,
               storageOut.name as storageOutName,
               ssg.name as supplierName
        from hms.pharma_stock_document sd
            left join system.sys_storage storageIn
                on storageIn.id = sd.storage_in_id and storageIn.is_active = true and storageIn.is_deleted = false
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
            left join system.sys_supplier_general ssg on sd.supplier_id = ssg.id
        where (coalesce(:#{#search.purposeIds},null) is null or sd.purpose_id in (:#{#search.purposeIds}) )
        and (coalesce(:#{#search.keyword},null) is null 
                or lower(sd.code) like concat('%',lower(:#{#search.keyword}),'%' )  
                or lower(sd.num) like concat('%',lower(:#{#search.keyword}),'%' )     
                or lower(ssg.name) like concat('%',lower(:#{#search.keyword}),'%' )     
                or lower(sd.goods_receiver) like concat('%',lower(:#{#search.keyword}),'%' )     
            )
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status ))
        and  (coalesce(:#{#search.isActive},null) is null or sd.is_active = :#{#search.isActive} )
        and  (coalesce(:#{#search.storageId},null) is null or sd.storage_in_id = :#{#search.storageId} )
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.supplierId},null) is null or sd.supplier_id = :#{#search.supplierId} )
        and  (sd.storage_in_id in (:#{#search.storageIds}) )
        and sd.is_deleted = false
        
    """, nativeQuery = true
    )
    fun searchStockSupplier(search: SearchStockSupplierRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        select sd.*,
               storageOut.name as storageOutName
        from  hms.pharma_stock_document sd
            left join system.sys_storage storageOut
                on storageOut.id = sd.storage_out_id and storageOut.is_active = true and storageOut.is_deleted = false
        where sd.is_deleted = false
        and(coalesce(:#{#search.purposeId},null) is null or sd.purpose_id = :#{#search.purposeId} )
        and (coalesce(:#{#search.storageOutId},null) is null or sd.storage_out_id = :#{#search.storageOutId} )
        and (sd.storage_out_id in (:#{#search.storageOutIds}) )
        and (coalesce(:#{#search.code},null) is null or lower(sd.code) like  concat('%',lower(:#{#search.code}),'%' ))
        and  (coalesce(:#{#search.fromDate},null) is null or sd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or sd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.status},null) is null or sd.status = cast(:#{#search.status?.name} as hms.stock_document_status ))
        
    """, nativeQuery = true
    )
    fun searchStockConsumption(
        search: SearchStockConsumptionRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection>

    @Query(
        """
        select psd.*, p.code as patientCode,
        exists(
            select 1 from hms.fee_pharma_stock_doc fpsd
            where fpsd.stock_doc_id = :id
        ) as alreadyPaid,
        fpsd.storage_status as storageExportStatus,
        exp.code as presCode
        from hms.pharma_stock_document psd
            left join hms.patient p on psd.patient_id = p.id
            left join hms.fee_pharma_stock_doc fpsd on psd.id = fpsd.id
            left join hms.pharma_document_pres pdp on psd.id = pdp.psd_id
            left join hms.exam_prescription exp on pdp.prescription_id = exp.id
        where psd.id = :id
        and psd.is_deleted = false and psd.is_active = true
    """, nativeQuery = true
    )
    fun findPresByDocumentId(id: UUID): StockDocumentProjection

    @Query(
        """
        select 
               psd.id         as stockDocumentId,
               r.code              as registerCode,
               psd.code          as stockCode,
               exp.code as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               gender.name          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name as approverName,
               psd.is_received as isReceived,
               case when pdp.prescription_id is null then 'RETAIL'
                    else 'PRESCRIPTION'
                    end as presType,
                doctor.full_name as doctorName 
        from  hms.pharma_stock_document psd
             left join  hms.patient p on psd.patient_id = p.id  and p.is_active = true and p.is_deleted = false
             left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
             left join  hms.fee_pharma_stock_doc fpsd on fpsd.stock_doc_id = psd.id
             left join hms.pharma_document_pres pdp on psd.id = pdp.psd_id
             left join  hms.exam_prescription exp on exp.id = pdp.prescription_id and exp.is_active = true and exp.is_deleted = false
             left join hms.register r on pdp.register_id = r.id and r.is_active = true and r.is_deleted = false
             left join system.sys_employee doctor on doctor.id = exp.doctor_id and doctor.is_active = true and doctor.is_deleted = false
        where psd.is_deleted = false and psd.is_active=true
        and (coalesce(:#{#search.purposeId},null) is null or psd.purpose_id = :#{#search.purposeId} )
        and (psd.purpose_id in (:#{#search.purposeIds}) )
        and (coalesce(:#{#search.stockCode},null) is null or lower(psd.code) like concat('%',lower(:#{#search.stockCode}),'%'))
        and (coalesce(:#{#search.presCode},null) is null or lower(exp.code) like concat('%',lower(:#{#search.presCode}),'%'))
        and (coalesce(:#{#search.registerCode},null) is null)
        and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
        and (coalesce(:#{#search.fromDate},null) is null or date(psd.created_at) >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or date(psd.created_at) <= :#{#search.toDate})
        and (coalesce(:#{#search.phoneNumber},null) is null or unaccent(lower(p.phone_number)) like concat('%',unaccent(lower(:#{#search.phoneNumber})),'%'))
        and (coalesce(:#{#search.address},null) is null or unaccent(lower(p.full_address)) like concat('%',unaccent(lower(:#{#search.address})),'%'))
        and (coalesce(:#{#search.siteId},null) is null or psd.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.storageId},null) is null or psd.storage_out_id = :#{#search.storageId})
        and fpsd.id is null
        and psd.is_received = true
    """, nativeQuery = true
    )
    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresProjection>


    @Query(
        """
        select 
               psd.id         as stockDocumentId,
               r.code              as registerCode,
               psd.code          as stockCode,
               exp.code as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               gender.name          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name as approverName,
               fpsd.storage_status as storageExportStatus,
               fpsd.payment_status as paymentStatus,
              psd.is_received as isReceived,
               case when pdp.prescription_id is null then 'RETAIL'
                    else 'PRESCRIPTION'
                    end as presType,
                fpsd.storage_status as storageExportStatus,
                doctor.full_name as doctorName,
                fp.fee_time as feeTime,
                fp.fee_date as feeDate
               
        from  hms.pharma_stock_document psd
             left join hms.patient p on psd.patient_id = p.id  and p.is_active = true and p.is_deleted = false
             left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
             left join hms.fee_pharma_stock_doc fpsd on fpsd.stock_doc_id = psd.id
             left join hms.fee_pharma fp on fpsd.fee_id = fp.id
             left join hms.pharma_document_pres pdp on psd.id = pdp.psd_id
             left join hms.register r on pdp.register_id = r.id and r.is_active = true and r.is_deleted = false
             left join  hms.exam_prescription exp on exp.id = pdp.prescription_id and exp.is_active = true and exp.is_deleted = false
             left join system.sys_employee doctor on doctor.id = exp.doctor_id and doctor.is_active = true and doctor.is_deleted = false

        where psd.is_deleted = false and psd.is_active=true 
        and(coalesce(:#{#search.purposeIds},null) is null or psd.purpose_id in (:#{#search.purposeIds}) )
        and (coalesce(:#{#search.stockCode},null) is null or lower(psd.code) like concat('%',lower(:#{#search.stockCode}),'%'))
        and (coalesce(:#{#search.presCode},null) is null or lower(exp.code) like concat('%',lower(:#{#search.presCode}),'%'))
        and (coalesce(:#{#search.registerCode},null) is null)
        and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
        and (coalesce(:#{#search.fromDate},null) is null or fp.fee_date>= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or fp.fee_date <= :#{#search.toDate})
        and (coalesce(:#{#search.phoneNumber},null) is null or unaccent(lower(p.phone_number)) like concat('%',unaccent(lower(:#{#search.phoneNumber})),'%'))
        and (coalesce(:#{#search.address},null) is null or unaccent(lower(p.full_address)) like concat('%',unaccent(lower(:#{#search.address})),'%'))
        and (coalesce(:#{#search.siteId},null) is null or psd.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.storageId},null) is null or psd.storage_out_id = :#{#search.storageId})
        
        and fpsd.id is not null
    """, nativeQuery = true
    )
    fun searchDispense(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresProjection>

    @Query(
        """
        select 
               psd.id         as stockDocumentId,
               r.code              as registerCode,
               psd.code          as stockCode,
               exp.code as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               gender.name          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name as approverName,
               fpsd.storage_status as storageExportStatus,
               fpsd.payment_status as paymentStatus,
               psd.is_received as isReceived,
               case when pdp.prescription_id is null then 'RETAIL'
                    else 'PRESCRIPTION'
                    end as presType,
                doctor.full_name as doctorName 

        from  hms.pharma_stock_document psd
             left join hms.patient p on psd.patient_id = p.id and p.is_active = true and p.is_deleted = false
             left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
             left join hms.fee_pharma_stock_doc fpsd on fpsd.stock_doc_id = psd.id
             left join hms.pharma_document_pres pdp on psd.id = pdp.psd_id
             left join hms.register r on pdp.register_id = r.id and r.is_active = true and r.is_deleted = false
             left join  hms.exam_prescription exp on exp.id = pdp.prescription_id and exp.is_active = true and exp.is_deleted = false
             left join system.sys_employee doctor on doctor.id = exp.doctor_id and doctor.is_active = true and doctor.is_deleted = false

        where psd.is_deleted = false and psd.is_active=true
        and(coalesce(:#{#search.purposeIds},null) is null or psd.purpose_id in (:#{#search.purposeIds}) )
        and (coalesce(:#{#search.stockCode},null) is null or lower(psd.code) like concat('%',lower(:#{#search.stockCode}),'%'))
        and (coalesce(:#{#search.presCode},null) is null or lower(exp.code) like concat('%',lower(:#{#search.presCode}),'%'))
        and (coalesce(:#{#search.registerCode},null) is null)
        and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
        and (coalesce(:#{#search.fromDate},null) is null or date(psd.created_at) >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or date(psd.created_at) <= :#{#search.toDate})
        and (coalesce(:#{#search.phoneNumber},null) is null or unaccent(lower(p.phone_number)) like concat('%',unaccent(lower(:#{#search.phoneNumber})),'%'))
        and (coalesce(:#{#search.address},null) is null or unaccent(lower(p.full_address)) like concat('%',unaccent(lower(:#{#search.address})),'%'))
        and (coalesce(:#{#search.siteId},null) is null or psd.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.storageId},null) is null or psd.storage_out_id = :#{#search.storageId})
        
        and psd.is_received = false
    """, nativeQuery = true
    )
    fun searchDeclined(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<StockDocumentPresProjection>

    fun existsByIdAndIsDeletedFalse(id: UUID): Boolean

    @Query(
        """
        select psd
        from  StockDocument psd
             left join  FeePharmaStockDoc fpsd on fpsd.stockDocId = psd.id
             left join StockDocumentPres pdp on psd.id = pdp.psdId
        where psd.isDeleted = false and psd.isActive = true
        and(coalesce(:#{#purposeId},null) is null or psd.purposeId = :#{#purposeId} )
        and fpsd.id is null
        and psd.isReceived = true
    """
    )
    fun allPendingPreses(purposeId: UUID): List<StockDocument>

    @Query(
        """
        select *
        from hms.pharma_stock_document psd
        where (coalesce(:#{#search.storageInId},null) is null or psd.storage_in_id = :#{#search.storageInId}) 
        and (coalesce(:#{#search.storageOutId},null) is null or psd.storage_out_id = :#{#search.storageOutId})
        and psd.is_deleted = false
        and psd.purpose_id = :#{#search.purposeId}
        and(coalesce(:#{#search.hasRefDoc},null) is null 
         or (:#{#search.hasRefDoc} = true and psd.stock_document_ref is not null)
            or (:#{#search.hasRefDoc} = false and psd.stock_document_ref is null))
    """, nativeQuery = true
    )
    fun searchStockTransferOtherSite(
        search: SearchStockTransferOtherSite,
        page: Pageable,
    ): Page<StockDocumentProjection>

    @Query(
        """
        SELECT * FROM (
    SELECT
        sd.id as id,
        sd.code as code,
        scls.name as storageOrderName,
        sercls.name as serviceName,
        ecls.full_name as userOrderName,
        sd.status as status,
        mu.storage_order_id as storage_order_filter_id,
        rscls.service_id as service_filter_id,
        mu.user_order as user_order_filter_id,
        sd.last_updated_at,
        sd.created_at,
        1 as branch_type 
    FROM 
        hms.pharma_stock_document sd
    INNER JOIN 
        hms.cls_materials_used mu ON sd.id = mu.stock_document
    LEFT JOIN 
        hms.register_service rscls ON rscls.service_id = mu.register_service_id AND rscls.is_deleted = FALSE
    LEFT JOIN 
        system.sys_service sercls ON sercls.id = rscls.service_id AND sercls.is_deleted = FALSE
    LEFT JOIN 
        system.sys_storage scls ON scls.id = mu.storage_order_id AND scls.is_deleted = FALSE
    LEFT JOIN 
        system.sys_employee ecls ON ecls.id = mu.user_order AND ecls.is_deleted = FALSE
    WHERE 
        sd.is_deleted = FALSE
        AND (coalesce(:#{#search.purposeId}, null) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (coalesce(:#{#search.code}, null) IS NULL OR lower(sd.code) LIKE concat('%', lower(:#{#search.code}), '%'))
        AND (coalesce(:#{#search.storageOutId}, null) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (coalesce(:#{#search.fromDate}, null) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (coalesce(:#{#search.toDate}, null) IS NULL OR sd.date <= :#{#search.toDate})
        AND (coalesce(:#{#search.status}, null) IS NULL OR sd.status = cast(:#{#search.status?.name} AS hms.stock_document_status))
        AND sd.site_id = :#{#search.siteId}
        
    UNION ALL

    SELECT
        sd.id as id,
        sd.code as code,
        sex.name as storageOrderName, 
        serex.name as serviceName,   
        eex.full_name as userOrderName,
        sd.status as status,
        expres.storage_id as storage_order_filter_id,
        ex.service_id as service_filter_id,
        expres.doctor_id as user_order_filter_id,
        sd.last_updated_at,
        sd.created_at,
        2 as branch_type 
    FROM 
        hms.pharma_stock_document sd
    INNER JOIN 
        hms.pharma_document_pres pdp ON pdp.psd_id = sd.id
    LEFT JOIN 
        hms.exam_prescription expres ON expres.id = pdp.prescription_id
    LEFT JOIN 
        hms.exam ex ON ex.id = pdp.exam_id
    LEFT JOIN 
        system.sys_service serex ON serex.id = ex.service_id AND serex.is_deleted = FALSE
    LEFT JOIN 
        system.sys_storage sex ON sex.id = expres.storage_id AND sex.is_deleted = FALSE -- Lấy từ expres.storage_id
    LEFT JOIN 
        system.sys_employee eex ON eex.id = expres.doctor_id AND eex.is_deleted = FALSE -- Lấy từ expres.doctor_id
    WHERE 
        sd.is_deleted = FALSE
        AND (coalesce(:#{#search.purposeId}, null) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (coalesce(:#{#search.code}, null) IS NULL OR lower(sd.code) LIKE concat('%', lower(:#{#search.code}), '%'))
        AND (coalesce(:#{#search.storageOutId}, null) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (coalesce(:#{#search.fromDate}, null) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (coalesce(:#{#search.toDate}, null) IS NULL OR sd.date <= :#{#search.toDate})
        AND (coalesce(:#{#search.status}, null) IS NULL OR sd.status = cast(:#{#search.status?.name} AS hms.stock_document_status))
        AND sd.site_id = :#{#search.siteId}
        
    ) AS combined_results
    WHERE (coalesce(:#{#search.storageOrderId}, null) IS NULL OR storage_order_filter_id = :#{#search.storageOrderId})
    AND (coalesce(:#{#search.serviceId}, null) IS NULL OR service_filter_id = :#{#search.serviceId})
    AND (coalesce(:#{#search.userOrderId}, null) IS NULL OR user_order_filter_id = :#{#search.userOrderId})
        
    """,
        countQuery = """
        SELECT COUNT(*) FROM (
            SELECT
                sd.id as id,
                1 as branch_type,
                mu.storage_order_id as storage_order_filter_id,
                rscls.service_id as service_filter_id,
                mu.user_order as user_order_filter_id
            FROM hms.pharma_stock_document sd
            INNER JOIN hms.cls_materials_used mu ON sd.id = mu.stock_document
            LEFT JOIN hms.register_service rscls ON rscls.service_id = mu.register_service_id AND rscls.is_deleted = FALSE
            WHERE sd.is_deleted = FALSE
            AND (coalesce(:#{#search.purposeId}, null) IS NULL OR sd.purpose_id = :#{#search.purposeId})
            AND (coalesce(:#{#search.code}, null) IS NULL OR lower(sd.code) LIKE concat('%', lower(:#{#search.code}), '%'))
            AND (coalesce(:#{#search.storageOutId}, null) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
            AND (coalesce(:#{#search.fromDate}, null) IS NULL OR sd.date >= :#{#search.fromDate})
            AND (coalesce(:#{#search.toDate}, null) IS NULL OR sd.date <= :#{#search.toDate})
            AND (coalesce(:#{#search.status}, null) IS NULL OR sd.status = cast(:#{#search.status?.name} AS hms.stock_document_status))
            AND sd.site_id = :#{#search.siteId}
            
            UNION ALL

            SELECT
                sd.id as id,
                2 as branch_type,
                expres.storage_id as storage_order_filter_id,
                ex.service_id as service_filter_id,
                expres.doctor_id as user_order_filter_id
            FROM hms.pharma_stock_document sd
            INNER JOIN hms.pharma_document_pres pdp ON pdp.psd_id = sd.id
            LEFT JOIN hms.exam_prescription expres ON expres.id = pdp.prescription_id
            LEFT JOIN hms.exam ex ON ex.id = pdp.exam_id
            WHERE sd.is_deleted = FALSE
            AND (coalesce(:#{#search.purposeId}, null) IS NULL OR sd.purpose_id = :#{#search.purposeId})
            AND (coalesce(:#{#search.code}, null) IS NULL OR lower(sd.code) LIKE concat('%', lower(:#{#search.code}), '%'))
            AND (coalesce(:#{#search.storageOutId}, null) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
            AND (coalesce(:#{#search.fromDate}, null) IS NULL OR sd.date >= :#{#search.fromDate})
            AND (coalesce(:#{#search.toDate}, null) IS NULL OR sd.date <= :#{#search.toDate})
            AND (coalesce(:#{#search.status}, null) IS NULL OR sd.status = cast(:#{#search.status?.name} AS hms.stock_document_status))
            AND sd.site_id = :#{#search.siteId}
        ) AS combined_results
        WHERE
            (coalesce(:#{#search.storageOrderId}, null) IS NULL OR storage_order_filter_id = :#{#search.storageOrderId})
        AND
            (coalesce(:#{#search.serviceId}, null) IS NULL OR service_filter_id = :#{#search.serviceId})
        AND
            (coalesce(:#{#search.userOrderId}, null) IS NULL OR user_order_filter_id = :#{#search.userOrderId})
    """,
        nativeQuery = true
    )
    fun searchStockWastage(search: SearchStockWastageRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        select psd.*, s.name as storageOutName
        from hms.pharma_stock_document psd
        left join 
            system.sys_storage s ON s.id = psd.storage_out_id and s.is_deleted = false
        where psd.is_deleted = false
        and psd.purpose_id = :#{#purposeId}
        and(coalesce(:#{#storageId},null) is null or (:#{#storageId} = psd.storage_out_id ))
    """, nativeQuery = true
    )
    fun searchUnregisterStockWastage(
        storageId: UUID,
        pageable: Pageable,
        purposeId: UUID,
    ): Page<StockDocumentProjection>

    @Query(
        """
        select 
            psdd.pharma_id as pharmaId,
            p.name as pharmaName,
            psdd.unit_id as unitId,
            unit.name as unitName,
            sum(coalesce(psdd.quantity,0)) as requestQuantity,
            sum(coalesce(psdd.stock_amount,0)) as stockAmount
            
        from hms.pharma_stock_document psd
            left join hms.pharma_stock_document_detail psdd on psd.id = psdd.psd_id and psdd.is_deleted = false
            left join system.sys_pharma p on p.id = psdd.pharma_id and p.is_deleted = false
            left join system.sys_category unit on unit.id = psdd.unit_id and psdd.is_deleted = false
        where psd.is_deleted = false
        and psd.id in (:stockWastageIds)
        group by psdd.pharma_id, p.id, psdd.unit_id, p.name,unit.name
    """, nativeQuery = true
    )
    fun calculateStockWastage(stockWastageIds: List<UUID>): List<CalculateStockWastageProjection>

    @Query(
        """
        select psdd.quantity as quantity,
        psd.patient_id,p.full_name as patientName,
        psd.code as stockDocumentCode ,
        psd.id
        from hms.pharma_stock_document_detail psdd
            left join hms.pharma_stock_document psd on psdd.psd_id = psd.id
            left join hms.patient p on psd.patient_id = p.id and p.is_deleted = false
        where psdd.psd_id in (:#{#request.stockWastageIds})
        and psdd.pharma_id = :#{#request.pharmaId}
        and psd.is_deleted = false
    """, nativeQuery = true
    )
    fun getDetailPatientByPharmaIdAndStockWastageIds(request: GetDetailPatientStockWastageRequest): List<DetailPatientStockWastageProjection>

    @Query(
        """
        select psd.*,
        storageOut.name as storageOutName,
        storageIn.name as storageInName
        from hms.pharma_stock_document psd
            left join system.sys_storage storageOut on psd.storage_out_id = storageOut.id
            left join system.sys_storage storageIn on psd.storage_in_id = storageIn.id
        where psd.is_active = true and psd.is_deleted = false
        and psd.purpose_id in (:#{#search.purposeIds})
        and  (coalesce(:#{#search.status},null) is null or psd.status = cast(:#{#search.status?.name} as hms.stock_document_status) )
        and  (coalesce(:#{#search.fromDate},null) is null or psd.date >= :#{#search.fromDate} )
        and  (coalesce(:#{#search.toDate},null) is null or psd.date <= :#{#search.toDate} )
        and  (coalesce(:#{#search.storageOutId},null) is null or psd.storage_out_id = :#{#search.storageOutId} )
        and  (coalesce(:#{#search.storageId},null) is null or psd.storage_out_id = :#{#search.storageId} or psd.storage_in_id = :#{#search.storageId} )
        and  (coalesce(:#{#search.code},null) is null or lower(psd.code) like concat('%',lower(:#{#search.code}),'%' )  )
        and (psd.storage_out_id in (:#{#search.storageOutIds}) or psd.storage_in_id in (:#{#search.storageInIds}) )
        and psd.site_id = :#{#search.siteId}
    """, nativeQuery = true
    )
    fun searchStockInventoryCheck(
        search: SearchStockInventoryCheckRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection>

    @Query(
        """
        with stockTransfer as(
            select psdd.pharma_id, sum(quantity) as transfered
            from hms.pharma_stock_document psd
                join hms.pharma_stock_document_detail psdd on psdd.psd_id = psd.id and psdd.is_deleted = false and psdd.is_active = true
            where psd.stock_document_ref = :issueId
            and psd.is_deleted = false
            and psd.is_active = true
            group by psdd.pharma_id
        )
        
        select greatest(coalesce(psdd.quantity,0) - coalesce(stockTransfer.transfered,0), 0) as lackQuantity,
                p.id as pharmaId,
                p.name as pharmaName,
                p.code as pharmaCode,
                unit.name as unitName
        from hms.pharma_stock_document psd
            join hms.pharma_stock_document_detail psdd on psdd.psd_id = psd.id and psdd.is_active = true and psdd.is_deleted = false
            left join stockTransfer on stockTransfer.pharma_id = psdd.pharma_id 
            left join system.sys_pharma p on psdd.pharma_id = p.id and p.is_deleted = false and p.is_active = true
            left join system.sys_category unit on psdd.unit_id = unit.id and unit.is_deleted = false and unit.is_active = true
        where psd.id = :issueId
        and psd.is_deleted = false and psd.is_active = true
    """, nativeQuery = true
    )
    fun getIssueLackTransferPharma(issueId: UUID): List<LackPharmaProjection>
    fun getByCodeAndIsActiveAndIsDeleted(
        code: String,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): MutableList<StockDocument>


}