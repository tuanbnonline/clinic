package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.ServiceInsuranceSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.ServiceInsuranceSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsurance
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsuranceDetail
import java.util.*

@Repository
interface ServiceInsuranceRepository : JpaRepository<ServiceInsurance, UUID> {

    @Query(
        value = """
       SELECT si.id                     AS serviceInsuranceId,
       hp.code                   AS patientCode,
       hr.code                   AS registerCode,
       hp.full_name              AS patientName,
       hp.year_of_birth          AS yearOfBirth,
       si.created_at             AS createdAt,
       si.total_insurance_amount AS totalInsuranceAmount,
       se.full_name              AS employee,
       f.fee_number              AS feeNumber,
       fee_type_map.name         AS feeType,
       si.register_id            AS registerId,
       si.status                 AS status,
       si.last_updated_at        AS lastUpdatedAt

FROM hms.service_insurance si
         LEFT JOIN hms.register hr ON si.register_id = hr.id
         LEFT JOIN hms.patient hp ON si.patient_id = hp.id
         LEFT JOIN system.sys_user su ON si.created_by = su.id
         LEFT JOIN
         system.sys_employee se ON su.employee_id = se.id
         LEFT JOIN system.sys_category gender on hp.gender = gender.id
         LEFT JOIN hms.fee f ON si.fee_id = f.id
         LEFT JOIN (VALUES ('T', 'Thu dịch vụ chỉ định'),
                                    ('A', 'Tạm ứng'),
                                    ('H', 'Hoàn trả'),
                                    ('G', 'Thu gói'),
                                    ('P', 'Thu thuốc')) AS fee_type_map(type, name)
                            ON f.fee_type::text = fee_type_map.type
WHERE hr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND (coalesce(:#{#searchModel.registerCode}, null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
  AND (coalesce(:#{#searchModel.patientName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.patientName}), '%'))
  AND (coalesce(:#{#searchModel.gender}, null) IS NULL OR hp.gender = :#{#searchModel.gender})
    AND (coalesce(:#{#siteId}, null) IS NULL OR si.site_id = :#{#siteId})
  AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_TIMESTAMP(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= TO_TIMESTAMP(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.fromDatePayment}, null) IS NULL OR si.created_at >= TO_TIMESTAMP(:#{#searchModel.fromDatePayment}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.toDatePayment}, null) IS NULL OR si.created_at <= TO_TIMESTAMP(:#{#searchModel.toDatePayment}, 'YYYY-MM-DD HH24:MI:SS'))

ORDER BY si.created_at DESC;
    """,
        nativeQuery = true
    )
    fun search(
        searchModel: ServiceInsuranceSearchModel?,
        siteId: UUID?,
        pageable: Pageable
    ): Page<ServiceInsuranceSearchDataModel>

    @Query(
        value = """
       SELECT sid.*
FROM hms.service_insurance_detail sid
LEFT JOIN hms.service_insurance si ON sid.service_insurance_id = si.id
WHERE si.register_id = :registerId 
AND (coalesce(:#{#insuranceId},null) is null or si.insurance_id = :#{#insuranceId})
    """,
        nativeQuery = true
    )
    fun getLstDetailsByInsuranceIdAndRegisterId(insuranceId: UUID?,  registerId: UUID): List<ServiceInsuranceDetail>
}