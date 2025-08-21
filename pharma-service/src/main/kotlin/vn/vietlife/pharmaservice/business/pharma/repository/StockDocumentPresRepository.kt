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
        select sdp 
        from StockDocumentPres sdp
        where (coalesce(:#{#search.isActive},null) is null )
    """
    )
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres>

    @Query(
        """
        select 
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
               psd.approver_name as approverName
        from hms.pharma_stock_document psd
             left join hms.patient p on psd.customer_id = p.id
             join system.sys_category c
                  on c.id = psd.purpose_id and c.is_active = true and c.is_deleted = false and c.code = :#{#retailCode.code}
        where psd.status = 1 and psd.is_received = true and psd.is_deleted = false and psd.is_active=true
        and (coalesce(:#{#search.presCode},null) is null or lower(unaccent(psd.code)) like concat('%',lower(unaccent(:#{#search.presCode})),'%'))
        and (coalesce(:#{#search.registerCode},null) is null)
        and (coalesce(:#{#search.patientName},null) is null or lower(unaccent(p.full_name)) like concat('%',lower(unaccent(:#{#search.patientName})),'%'))
    """, nativeQuery = true
    )
    fun searchPending(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
    ): Page<StockDocumentPresPendingProjection>

    @Query(
        """
        select p.id as PID, p.full_name as fullName, p.phone_number as phoneNumber, epp.id as predId, ex.doctor_id as presDoctorId
        from hms.exam_protocol_pres epp
         join hms.exam ex on epp.exam_id = ex.id
         left join hms.patient p on ex.patient_id = p.id
        where epp.status = 1
        
        union all
        
        select p.id, p.full_name, p.phone_number, psd.id, null
        from hms.pharma_stock_document psd
        left join hms.patient p on psd.patient_id = p.id
        join system.sys_category c
              on c.id = psd.purpose_id and c.is_active = true and c.is_deleted = false and c.code = :#{#retailCode.code}
        where psd.status = 1 
    """, nativeQuery = true
    )
    fun searchByPatient(
        search: PresPatientSearchRequestDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<PresPatientSearchProjection>

    @Query(
        """
        select 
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
               psd.approver_name as approverName
        from hms.pharma_stock_document psd
             left join hms.patient p on psd.customer_id = p.id
             join system.sys_category c
                  on c.id = psd.purpose_id and c.is_active = true and c.is_deleted = false and c.code = :#{#retailCode.code}
        where psd.status = 2 and psd.is_deleted = false and psd.is_active=true
        and (coalesce(:#{#search.presCode},null) is null or lower(unaccent(psd.code)) like concat('%',lower(unaccent(:#{#search.presCode})),'%'))
        and (coalesce(:#{#search.registerCode},null) is null)
        and (coalesce(:#{#search.patientName},null) is null or lower(unaccent(p.full_name)) like concat('%',lower(unaccent(:#{#search.patientName})),'%'))
    """, nativeQuery = true
    )
    fun searchDispense(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<StockDocumentPresPendingProjection>


    @Query(
        """
        select 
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
               psd.approver_name as approverName
        from hms.pharma_stock_document psd
             left join hms.patient p on psd.customer_id = p.id
             join system.sys_category c
                  on c.id = psd.purpose_id and c.is_active = true and c.is_deleted = false and c.code = :#{#retailCode.code}
        where psd.status = 1 and psd.is_received = false and psd.is_deleted = false and psd.is_active=true
        and (coalesce(:#{#search.presCode},null) is null or lower(unaccent(psd.code)) like concat('%',lower(unaccent(:#{#search.presCode})),'%'))
        and (coalesce(:#{#search.registerCode},null) is null)
        and (coalesce(:#{#search.patientName},null) is null or lower(unaccent(p.full_name)) like concat('%',lower(unaccent(:#{#search.patientName})),'%'))
    """, nativeQuery = true
    )
    fun searchDeclined(
        search: SearchStockDocumentPresDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
    ): Page<StockDocumentPresPendingProjection>

}