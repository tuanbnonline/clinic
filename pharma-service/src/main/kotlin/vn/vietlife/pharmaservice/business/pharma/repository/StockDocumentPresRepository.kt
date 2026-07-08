package vn.vietlife.pharmaservice.business.pharma.repository


import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PresPatientSearchProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaStockDoc
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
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
        select p.id as PID, p.full_name as fullName, p.phone_number as phoneNumber, pdp.id as predId, pdp.doctor_id as presDoctorId
        from hms.pharma_document_pres pdp
         join hms.pharma_stock_document psd on pdp.psd_id = psd.id
         left join hms.patient p on pdp.patient_id = p.id
        where psd.status = cast(:#{#pharmaStockDocumentWaitingExport.name} as hms.stock_document_status)
        
        union all
        
        select p.id, p.full_name, p.phone_number, psd.id, null
        from hms.pharma_stock_document psd
        left join hms.patient p on psd.patient_id = p.id
        join system.sys_category c
              on c.id = psd.purpose_id and c.is_active = true and c.is_deleted = false and c.code = :#{#retailCode.code}
        where psd.status = cast(:#{#pharmaStockDocumentWaitingExport.name} as hms.stock_document_status) 
    """, nativeQuery = true
    )
    fun searchByPatient(
        search: PresPatientSearchRequestDTO,
        pageable: Pageable,
        retailCode: StockDocPurpose = StockDocPurpose.XBLNT,
        pharmaStockDocumentWaitingExport: StockDocumentStatus = StockDocumentStatus.WAITING_EXPORT,
    ): Page<PresPatientSearchProjection>

    @Query(
        """
        select sdp
        from StockDocument sd  
            left join StockDocumentPres sdp on sdp.psdId = sd.id 
        where sdp.id = :prescriptionId
        and sd.isDeleted = false
        and 
            not exists (
                select 1
                from FeePharma f
                    left join FeePharmaStockDoc fpst on f.id = fpst.feeId
                where fpst.stockDocId = sd.id
                and f.isDeleted = false
            )
    """
    )
    fun findFirstByPrescriptionId(prescriptionId: UUID): StockDocumentPres?

    //Tìm chứng từ gắn với đơn thuốc mà chưa thanh toán
    @Query(
        """
        select sd
        from StockDocument sd  
            left join StockDocumentPres sdp on sdp.psdId = sd.id 
        where sdp.prescriptionId = :prescriptionId
        and sd.isDeleted = false
        and 
            not exists (
                select 1
                from FeePharma f
                    left join FeePharmaStockDoc fpst on f.id = fpst.feeId
                where fpst.stockDocId = sd.id
                and f.isDeleted = false
            )
    """
    )
    fun findStockDocumentByPrescriptionIdUnPaid(prescriptionId: UUID): StockDocument?
    fun deleteByPrescriptionId(prescriptionId: UUID)


    fun findByPsdIdAndPrescriptionId(psdId: UUID, prescriptionId: UUID): StockDocumentPres

    @Query(
        """
        select fpsd
        from StockDocument sd
            left join FeePharmaStockDoc fpsd on sd.id = fpsd.stockDocId
        where sd.id = :psdId
    """
    )
    fun getFeePharmaByPsdId(psdId: UUID): FeePharmaStockDoc?

    @Query(
        """
        select 
               psd.id         as id,
               psd.code          as code
        from  hms.pharma_stock_document psd
             left join  hms.patient p on psd.patient_id = p.id  and p.is_active = true and p.is_deleted = false
             left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
             left join  hms.fee_pharma_stock_doc fpsd on fpsd.stock_doc_id = psd.id
             left join hms.pharma_document_pres pdp on psd.id = pdp.psd_id
             left join  hms.exam_prescription exp on exp.id = pdp.prescription_id and exp.is_active = true and exp.is_deleted = false
             left join hms.register r on pdp.register_id = r.id and r.is_active = true and r.is_deleted = false
             left join system.sys_employee doctor on doctor.id = exp.doctor_id and doctor.is_active = true and doctor.is_deleted = false
        where psd.is_deleted = false and psd.is_active=true
        and (psd.purpose_id in (:#{#search.purposeIds}) )
        and (coalesce(:#{#search.presCode},null) is null or exp.code=:#{#search.presCode})
        and (coalesce(:#{#search.siteId},null) is null or psd.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.storageId},null) is null or psd.storage_out_id = :#{#search.storageId})
        and fpsd.id is null
        and psd.is_received = true
        order by psd.created_at desc 
    """, nativeQuery = true
    )
    fun findStockDocumentByPresCode(search: SearchStockDocumentPresDTO): StockDocumentProjection?

}