package vn.vietlife.pharmaservice.business.pharma.repository


import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPresPendingProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import java.util.*

interface StockDocumentPresRepository : JpaRepository<StockDocumentPres, UUID> {

    @Query(
        """
        SELECT sdp 
        FROM StockDocumentPres sdp
        WHERE (COALESCE(:#{#search.isActive}, NULL) IS NULL )
    """
    )
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres>

    @Query(
        """
        SELECT 
               psd.id         as stockDocumentId,
               'RETAIL'          as presType,
               null              as registerCode,
               psd.code          as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               p.gender          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name AS approverName
        FROM hms.pharma_stock_document psd
             LEFT JOIN hms.patient p ON psd.customer_id = p.id
             JOIN system.sys_category c
                  ON c.id = psd.purpose_id AND c.is_active = true AND c.is_deleted = false AND c.code = :#{#retailCode.code}
        WHERE psd.status = 1 AND psd.is_received = true AND psd.is_deleted = false AND psd.is_active=true
        AND (COALESCE(:#{#search.presCode}, NULL) IS NULL OR LOWER(UNACCENT(psd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.presCode}, '%')))
        AND (COALESCE(:#{#search.registerCode}, NULL) is null)
        AND (COALESCE(:#{#search.patientName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.patientName}, '%')))
    """, nativeQuery = true
    )
    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection>

    @Query(
        """
        SELECT p.id AS PID, p.full_name AS fullName, p.phone_number AS phoneNumber, epp.id AS predId, ex.doctor_id AS presDoctorId
        FROM hms.exam_protocol_pres epp
         JOIN hms.exam ex ON epp.exam_id = ex.id
         LEFT JOIN hms.patient p ON ex.patient_id = p.id
        WHERE epp.status = 1
        
        union all
        
        SELECT p.id, p.full_name, p.phone_number, psd.id, null
        FROM hms.pharma_stock_document psd
        LEFT JOIN hms.patient p ON psd.patient_id = p.id
        JOIN system.sys_category c
              ON c.id = psd.purpose_id AND c.is_active = true AND c.is_deleted = false AND c.code = :#{#retailCode.code}
        WHERE psd.status = 1 
    """, nativeQuery = true
    )
    fun searchByPatient(
        search: PresPatientSearchRequestDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<PresPatientSearchProjection>

    @Query(
        """
        SELECT 
               psd.id         as stockDocumentId,
               'RETAIL'          as presType,
               null              as registerCode,
               psd.code          as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               p.gender          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name AS approverName
        FROM hms.pharma_stock_document psd
             LEFT JOIN hms.patient p ON psd.customer_id = p.id
             JOIN system.sys_category c
                  ON c.id = psd.purpose_id AND c.is_active = true AND c.is_deleted = false AND c.code = :#{#retailCode.code}
        WHERE psd.status = 2 AND psd.is_deleted = false AND psd.is_active=true
        AND (COALESCE(:#{#search.presCode}, NULL) IS NULL OR LOWER(UNACCENT(psd.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.presCode}, '%')))
        AND (COALESCE(:#{#search.registerCode}, NULL) is null)
        AND (COALESCE(:#{#search.patientName}, NULL) IS NULL OR LOWER(UNACCENT(p.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.patientName}, '%')))
    """, nativeQuery = true
    )
    fun searchDispense(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<StockDocumentPresPendingProjection>


    @Query(
        """
        SELECT 
               psd.id         as stockDocumentId,
               'RETAIL'          as presType,
               null              as registerCode,
               psd.code          as presCode,
               p.code            as patientCode,
               p.full_name       as patientName,
               p.gender          as gender,
               p.date_of_birth   as patientDob,
               p.full_address         as patientAdd,
               psd.created_at    as createdAt,
               psd.approver_name AS approverName
        FROM hms.pharma_stock_document psd
             LEFT JOIN hms.patient p ON psd.customer_id = p.id
             JOIN system.sys_category c
                  ON c.id = psd.purpose_id AND c.is_active = true AND c.is_deleted = false AND c.code = :#{#retailCode.code}
        WHERE psd.status = 1 AND psd.is_received = false AND psd.is_deleted = false AND psd.is_active=true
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