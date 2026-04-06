package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.InsurancePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.InsurancePaymentSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InsurancePayment
import java.util.*

@Repository
interface InsurancePaymentRepository : JpaRepository<InsurancePayment, UUID> {

    @Query(
        value = """
       SELECT i.id              AS insurancePaymentId,
       i.service_insurance_id   AS serviceInsuranceId,
       hp.code                  AS patientCode,
       hr.code                  AS registerCode,
       hp.full_name             AS patientName,
       hp.date_of_birth         AS dateOfBirth,
       gender.name              AS gender,
       i.total_insurance_amount AS totalInsuranceAmount,
       i.status                 AS status,
       i.paid_amount            AS paidAmount,
       i.payment_date           AS paymentDate,
       payment_method.name      AS paymentMethod,
       i.note                   AS note

FROM hms.insurance_payment i
         LEFT JOIN hms.service_insurance si ON i.service_insurance_id = si.id
         LEFT JOIN hms.register hr ON si.register_id = hr.id
         LEFT JOIN hms.patient hp ON si.patient_id = hp.id
         LEFT JOIN system.sys_category gender on hp.gender = gender.id
         LEFT JOIN system.sys_category payment_method on i.payment_method = payment_method.id
  
WHERE hr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND (coalesce(:#{#searchModel.registerCode}, null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
  AND (coalesce(:#{#searchModel.patientName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.patientName}), '%'))
  AND (coalesce(:#{#searchModel.gender}, null) IS NULL OR hp.gender = :#{#searchModel.gender})
  AND (coalesce(:#{#siteId}, null) IS NULL OR i.site_id = :#{#siteId})
  AND (coalesce(:#{#searchModel.status}, null) IS NULL OR i.status = :#{#searchModel.status})
  AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_TIMESTAMP(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD'))
  AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth < TO_TIMESTAMP(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD') + interval '1 day')
  AND (coalesce(:#{#searchModel.fromDatePayment}, null) IS NULL OR i.payment_date >= TO_TIMESTAMP(:#{#searchModel.fromDatePayment}, 'YYYY-MM-DD'))
  AND (coalesce(:#{#searchModel.toDatePayment}, null) IS NULL OR i.payment_date < TO_TIMESTAMP(:#{#searchModel.toDatePayment}, 'YYYY-MM-DD') + interval '1 day')

ORDER BY i.payment_date DESC;
    """,
        nativeQuery = true
    )
    fun search(
        searchModel: InsurancePaymentSearchModel?,
        siteId: UUID?,
        pageable: Pageable
    ): Page<InsurancePaymentSearchDataModel>
}