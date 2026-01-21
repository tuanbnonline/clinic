package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.pharmaservice.business.pharma.dto.request.FeePharmaSearchModel
import vn.vietlife.pharmaservice.business.pharma.dto.response.FeePharmaResponse
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.FeePharmaProjection
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharma
import java.time.LocalDate
import java.util.*

interface FeePharmaRepository : JpaRepository<FeePharma, UUID> {

    @Query(
        """
        select fp.*,
            r.code as registerCode,
            ep.code as prescriptionCode,
            p.code as patientCode,
            p.full_name as patientName,
            gender.name as patientGender,
             p.date_of_birth as patientDob,
             p.full_address as patientAddress,
             doctor.full_name as doctorName,
             fpe.full_name as feePaymentEmpName,
             fpsd.stock_doc_id as stockDocumentId,
             psd.code as stockDocumentCode
        from hms.fee_pharma fp
            left join hms.fee_pharma_stock_doc fpsd on fp.id = fpsd.fee_id
            left join hms.pharma_stock_document psd on fpsd.stock_doc_id = psd.id and psd.is_deleted = false and psd.is_active = true
            left join hms.pharma_document_pres psdp on psd.id = psdp.psd_id
            left join hms.register r on psdp.register_id = r.id and r.is_active = true and r.is_deleted = false
            left join hms.patient p on psd.patient_id = p.id and p.is_active = true and p.is_deleted = false
            left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
            left join hms.exam_prescription ep on psdp.prescription_id = ep.id and ep.is_active = true and ep.is_deleted = false
            left join system.sys_employee doctor on doctor.id = ep.doctor_id and doctor.is_active = true and doctor.is_deleted = false
            left join system.sys_employee fpe on fp.fee_payment_emp = fpe.id and fpe.is_active = true and fpe.is_deleted = false
        where fp.is_active = true
            and fp.is_deleted = false
            and fp.is_cancel = false
            and (coalesce(:#{#search.feeNumber}) is null or lower(fp.fee_number) ilike concat('%', lower(:#{#search.feeNumber}), '%'))
            and (coalesce(:#{#search.registerCode}) is null or lower(r.code) ilike concat('%', lower(:#{#search.registerCode}), '%'))
            and (coalesce(:#{#search.fromDate}) is null or date(fp.created_at) >= :#{#search.fromDate})
            and (coalesce(:#{#search.toDate}) is null or date(fp.created_at) <= :#{#search.toDate})
            and (coalesce(:#{#search.patientName}) is null or lower(p.full_name) ilike concat('%', lower(:#{#search.patientName}), '%'))
            and (coalesce(:#{#search.patientPhoneNumber}) is null or lower(p.phone_number) ilike concat('%', lower(:#{#search.patientPhoneNumber}), '%'))
            and (coalesce(:#{#search.patientAddress}) is null or lower(p.full_address) ilike concat('%', lower(:#{#search.patientAddress}), '%'))
    """, nativeQuery = true
    )
    fun search(search: FeePharmaSearchModel, pageable: Pageable): Page<FeePharmaProjection>

    @Query(
        """
    SELECT f.id AS feeId,
    f.fee_number AS feeNumber,
    f.fee_payment_total AS feePaymentTotal,
    f.fee_discount AS feeDiscount,
    r.code AS registerCode,
    p.full_name AS patientName
FROM hms.fee_pharma f
LEFT JOIN hms.register r ON f.register_id = r.id
LEFT JOIN hms.patient p ON f.pid = p.id
WHERE f.is_active = TRUE
  AND f.is_deleted = false
  AND (f.fee_status is null or f.fee_status = :feeStatus)
  AND f.fee_date = :feeDate
  AND f.site_id = :siteId
    """, nativeQuery = true
    )
    fun getAllFeeCompleteByFeeStatusAndFeeDate(
        feeStatus: Int?,
        feeDate: LocalDate?,
        siteId: UUID?
    ): List<FeePharmaResponse>

    fun findAllByIdIn(ids: MutableCollection<UUID>): MutableList<FeePharma>
}