package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue.SearchStockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn.SearchStockReturnRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocPurposeProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresPendingProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

interface StockDocumentRepository : JpaRepository<StockDocument, UUID> {

    @Query(
        """
        SELECT sd.*,c2.name AS storageInName
        FROM hms.pharma_stock_document sd
            LEFT JOIN system.sys_category c
                  ON c.id = sd.purpose_id AND c.is_active = true AND c.is_deleted = false
            LEFT JOIN system.sys_storage c2
                ON c2.id = sd.storage_in_id AND c2.is_active = true AND c2.is_deleted = false
        WHERE (COALESCE(:#{#search.stockDocPurpose}, NULL) IS NULL OR c.code = :#{#search.stockDocPurpose.code})
        AND (COALESCE(:#{#search.keyword}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%')))
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR sd.is_active = :#{#search.isActive})
        AND (COALESCE(:#{#search.customerId}, NULL) IS NULL OR sd.customer_id = :#{#search.customerId})
        AND sd.is_deleted = false
        ORDER BY sd.date desc
    """, nativeQuery = true
    )
    fun search(search: SearchStockDocumentRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        SELECT c.id,c.code,c.name
        FROM system.sys_category c
            JOIN system.sys_group_category gc ON c.group_id = gc.id AND gc.code = :groupCode
        WHERE c.code IN (:codes)
    """, nativeQuery = true
    )
    fun getPurposeOptionsByCodes(codes: List<String>, groupCode: String): List<StockDocPurposeProjection>


    fun findFirstByIdAndIsDeletedFalse(id: UUID): StockDocument?

    @Query(
        """
        SELECT c.id
        FROM system.sys_category c
                 JOIN system.sys_group_category gc ON gc.id = c.group_id
        WHERE gc.code = :purposeGroupCode
          AND c.code = :purposeCode
          AND c.is_deleted = false AND gc.is_deleted = false
        limit 1
    """, nativeQuery = true
    )
    fun getPurposeIdByCode(
        purposeCode: String,
        purposeGroupCode: String = CategoryGroupCode.STOCK_DOC_PURPOSE.code,
    ): UUID?

    @Query(
        """
        SELECT sd.*,
               storageIn.name AS storageInName,
               storageOut.name AS storageOutName,
               (SELECT count(distinct sdd.pharma_id) 
                    FROM hms.pharma_stock_document_detail sdd
                    WHERE sdd.is_deleted = false AND sdd.is_active = true
                    AND sdd.psd_id = sd.id
                ) AS numberOfGoods
        FROM hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
        WHERE 1=1
        AND (COALESCE(:#{#search.storageInId}, NULL) IS NULL OR sd.storage_in_id = :#{#search.storageInId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        AND sd.purpose_id = :#{#search.purposeId}
    """, nativeQuery = true
    )
    fun searchStockTransfer(search: SearchStockTransferRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        SELECT sd.*,
               storageIn.name AS storageInName,
               storageOut.name AS storageOutName
        FROM hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
        WHERE sd.purpose_id IN (:purposeIds)
        AND (COALESCE(:#{#search.storageInId}, NULL) IS NULL OR sd.storage_in_id = :#{#search.storageInId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status.name()} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """, nativeQuery = true
    )
    fun searchStockIssue(
        search: SearchStockIssueRequest,
        purposeIds: List<UUID>,
        pageable: Pageable,
    ): Page<StockDocumentProjection>


    @Query(
        """
        SELECT sd.*,
               storageIn.name AS storageInName,
               storageOut.name AS storageOutName,
               (SELECT sum(COALESCE(psdd.price_cost * psdd.quantity,0)) 
                FROM hms.pharma_stock_document_detail psdd
                WHERE psdd.psd_id = sd.id AND psdd.is_deleted = false
               ) AS totalCostPrice
        FROM hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """,
        countQuery = """
        SELECT count(1)
        FROM hms.pharma_stock_document sd
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = :#{#search.status})
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """,
        nativeQuery = true
    )
    fun searchStockDrugDisposal(
        search: SearchStockDrugDisposalRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection>


    @Query(
        """
        SELECT sd.*,
           storageIn.name AS storageInName,
           storageOut.name AS storageOutName,
            pharmaType.name AS pharmaTypeName,
            purpose.name AS purposeName
        from  hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
            LEFT JOIN system.sys_pharma_type pharmaType
                ON sd.pharma_type_id = pharmaType.id AND pharmaType.is_active = true AND pharmaType.is_deleted = false
            LEFT JOIN system.sys_category purpose
                ON sd.purpose_id = purpose.id AND purpose.is_deleted = false AND purpose.is_active = true
            WHERE sd.id = :id
    """, nativeQuery = true
    )
    fun findByIdDetail(id: UUID): StockDocumentProjection

    @Query(
        """
        with detail_agg AS (
            select
                psd_id,
                sum(COALESCE(total_cost_value, 0)) AS totalCostValue,
                sum(COALESCE(total_payment, 0)) AS totalPayment
            from  hms.pharma_stock_document_detail
            WHERE is_deleted = false
            GROUP BY psd_id
        )
            
        SELECT sd.*,
               storageIn.name AS storageInName,
               storageOut.name AS storageOutName,
               coalesce(da.totalCostValue, 0) AS totalCostValue,
               coalesce(da.totalPayment, 0) AS totalPayment
        from  hms.pharma_stock_document sd
            LEFT JOIN detail_agg da ON da.psd_id = sd.id
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """,
        countQuery = """
        SELECT count(1)
        from  hms.pharma_stock_document sd
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """,
        nativeQuery = true
    )
    fun searchStockClearance(search: SearchStockClearanceRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        SELECT sd.*,
               storageIn.name AS storageInName,
               storageOut.name AS storageOutName,
               (SELECT count(distinct sdd.pharma_id) 
                    FROM hms.pharma_stock_document_detail sdd
                    WHERE sdd.is_deleted = false AND sdd.is_active = true
                    AND sdd.psd_id = sd.id
                    AND sdd.pharma_id is not null
                ) AS numberOfGoods
        from  hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.storageInId}, NULL) IS NULL OR sd.storage_in_id = :#{#search.storageInId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """,
        countQuery = """
        SELECT count(1)
        from  hms.pharma_stock_document sd
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.storageInId}, NULL) IS NULL OR sd.storage_in_id = :#{#search.storageInId})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND sd.is_deleted = false
        
    """,
        nativeQuery = true
    )
    fun searchStockReturn(search: SearchStockReturnRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        SELECT sd.*
        from  hms.pharma_stock_document sd
        WHERE sd.is_deleted = false AND sd.is_active=true
        AND (COALESCE(:stockNum,null) IS NULL OR sd.num = :stockNum)
        AND sd.purpose_id IN (:purposeIds)
    """, nativeQuery = true
    )
    fun getAvailableStockReturn(stockNum: String?, purposeIds: List<UUID>): List<StockDocumentProjection>

    @Query(
        """
        SELECT sd.*,
               storageIn.name AS storageInName,
               storageOut.name AS storageOutName,
               ssg.name AS supplierName
        FROM hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageIn
                ON storageIn.id = sd.storage_in_id AND storageIn.is_active = true AND storageIn.is_deleted = false
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
            LEFT JOIN system.sys_supplier_general ssg ON sd.supplier_id = ssg.id
        WHERE (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.keyword}, NULL) IS NULL 
                OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%')))  
                OR LOWER(UNACCENT(sd.num)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%')))     
                OR LOWER(UNACCENT(ssg.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%')))     
                OR LOWER(UNACCENT(sd.goods_receiver)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%')))     
            )
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR sd.is_active = :#{#search.isActive})
        AND sd.is_deleted = false
        
    """, nativeQuery = true
    )
    fun searchStockSupplier(search: SearchStockSupplierRequest, pageable: Pageable): Page<StockDocumentProjection>

    @Query(
        """
        SELECT sd.*,
               storageOut.name AS storageOutName
        from  hms.pharma_stock_document sd
            LEFT JOIN system.sys_storage storageOut
                ON storageOut.id = sd.storage_out_id AND storageOut.is_active = true AND storageOut.is_deleted = false
        WHERE sd.is_deleted = false
        AND (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR sd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.storageOutId}, NULL) IS NULL OR sd.storage_out_id = :#{#search.storageOutId})
        AND (COALESCE(:#{#search.code}, NULL) IS NULL OR LOWER(UNACCENT(sd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.code}, '%')))
        AND (COALESCE(:#{#search.fromDate}, NULL) IS NULL OR sd.date >= :#{#search.fromDate})
        AND (COALESCE(:#{#search.toDate}, NULL) IS NULL OR sd.date <= :#{#search.toDate})
        AND (COALESCE(:#{#search.status}, NULL) IS NULL OR sd.status = CAST(:#{#search.status} AS hms.stock_document_status))
        
    """, nativeQuery = true
    )
    fun searchStockConsumption(
        search: SearchStockConsumptionRequest,
        pageable: Pageable,
    ): Page<StockDocumentProjection>

    @Query(
        """
        SELECT psd.*, p.code AS patientCode
        FROM hms.pharma_stock_document psd
            LEFT JOIN hms.patient p ON psd.patient_id = p.id
        WHERE psd.id = :id
        AND psd.is_deleted = false AND psd.is_active = true
    """, nativeQuery = true
    )
    fun findPresByDocumentId(id: UUID): StockDocumentProjection

    @Query(
        """
        SELECT 
               psd.id         as stockDocumentId,
               null              as registerCode,
               psd.code          as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               gender.name          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name AS approverName
        from  hms.pharma_stock_document psd
             left join  hms.patient p ON psd.patient_id = p.id
             LEFT JOIN system.sys_category gender ON p.gender = gender.id AND gender.is_active = true AND gender.is_deleted = false
             left join  hms.fee_pharma_stock_doc fpsd ON fpsd.stock_doc_id = psd.id
        WHERE psd.is_deleted = false AND psd.is_active=true
        AND (COALESCE(:#{#search.purposeId}, NULL) IS NULL OR psd.purpose_id = :#{#search.purposeId})
        AND (COALESCE(:#{#search.presCode}, NULL) IS NULL OR LOWER(UNACCENT(psd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.presCode}, '%')))
        AND (COALESCE(:#{#search.registerCode}, NULL) is null)
        AND (COALESCE(:#{#search.patientName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.patientName}, '%')))
        AND fpsd.id is null
    """, nativeQuery = true
    )
    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection>


    @Query(
        """
        SELECT 
               psd.id         as stockDocumentId,
               null              as registerCode,
               psd.code          as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               gender.name          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name AS approverName,
               fpsd.storage_status AS storageExportStatus,
               fpsd.payment_status AS paymentStatus
        from  hms.pharma_stock_document psd
             LEFT JOIN hms.patient p ON psd.patient_id = p.id
             LEFT JOIN system.sys_category gender ON p.gender = gender.id AND gender.is_active = true AND gender.is_deleted = false
             LEFT JOIN hms.fee_pharma_stock_doc fpsd ON fpsd.stock_doc_id = psd.id
        WHERE psd.is_deleted = false AND psd.is_active=true
        AND (COALESCE(:#{#search.presCode}, NULL) IS NULL OR LOWER(UNACCENT(psd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.presCode}, '%')))
        AND (COALESCE(:#{#search.registerCode}, NULL) is null)
        AND (COALESCE(:#{#search.patientName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.patientName}, '%')))
        AND fpsd.id is not null
    """, nativeQuery = true
    )
    fun searchDispense(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection>

    @Query(
        """
        SELECT 
               psd.id         as stockDocumentId,
               null              as registerCode,
               psd.code          as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               p.gender          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name AS approverName
        from  hms.pharma_stock_document psd
             LEFT JOIN hms.his_patient p ON psd.customer_id = p.id
        WHERE psd.status = CAST(:stockDocumentStatus AS hms.stock_document_status)  AND psd.is_deleted = false AND psd.is_active=true
        AND (COALESCE(:#{#search.presCode}, NULL) IS NULL OR LOWER(UNACCENT(psd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.presCode}, '%')))
        AND (COALESCE(:#{#search.registerCode}, NULL) is null)
        AND (COALESCE(:#{#search.patientName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.patientName}, '%')))
    """, nativeQuery = true
    )
    fun searchDeclined(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<StockDocumentPresPendingProjection>
}