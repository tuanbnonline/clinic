package vn.vietlife.pharmaservice.business.pharma.repository


import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.CategoryCode
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres

interface StockDocumentPresRepository : JpaRepository<StockDocumentPres, Long> {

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
        select sdp
        from StockDocumentPres sdp
        where (coalesce(:#{#search.isActive},null) is null )
    """
    )
    fun searchPending(search: SearchStockDocumentPresDTO, pageable: Pageable): Page<StockDocumentPres>

    @Query(
        """
        select p.id as PID, p.full_name as fullName, p.phone_number as phoneNumber, epp.id as predId, ex.doctor_id as presDoctorId
        from exam_protocol_pres epp
         join his_exam ex on epp.exam_id = ex.id
         left join his_patient p on ex.patient_id = p.id
        where epp.status = 1
        
        union all
        
        select p.id, p.full_name, p.phone_number, psd.id, null
        from pharma_stock_document psd
        left join his_patient p on psd.patient_id = p.id
        join system.sys_category c
              on c.id = psd.purpose_id and c.is_active = true and c.is_deleted = false and c.code = :#{#retailCode.code}
        where psd.status = 1
    """, nativeQuery = true
    )
    fun searchByPatient(
        search: PresPatientSearchRequestDTO,
        pageable: Pageable,
        retailCode: CategoryCode = CategoryCode.XBLNT,
    ): Page<PresPatientSearchProjection>

}