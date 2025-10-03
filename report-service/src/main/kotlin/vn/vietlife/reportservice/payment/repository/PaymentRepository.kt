package vn.vietlife.reportservice.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.payment.dto.DiscountPrintRes
import vn.vietlife.reportservice.payment.dto.FeeAdvancePrintRes
import java.util.*

@Repository
interface PaymentRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
       SELECT fd.id                                                         AS discountId,
       fd.discount_no                                                AS discountNo,
       hp.code                                                       AS customerCode,
       hr.code                                                       AS registerCode,
       hp.full_name                                                  AS customerName,
       gender.name                                                   as gender,
       ((SELECT EXTRACT(YEAR FROM CURRENT_DATE)) - hp.year_of_birth) AS age,
       hp.full_address                                               AS fullAddress,
       fd.discount_total                                             AS discountTotal,
       sc.name                                                       AS discountReason,
       ss.name                                                       AS siteName,
       ss.full_add                                                   AS siteAddress,
       ss.phone_number                                               AS sitePhone,
       ss.email                                                      AS siteEmail,
       ss.fax_number                                                 AS siteFax,
       fd.fee_discount_time                                          AS feeDiscountTime,
       se.full_name                                                  AS createdBy
FROM hms.fee_discount fd
         LEFT JOIN hms.patient hp ON fd.patient_id = hp.id
         LEFT JOIN hms.register hr ON fd.register_id = hr.id
         LEFT JOIN system.sys_site ss ON fd.site_id = ss.id
         LEFT JOIN system.sys_category sc ON fd.discount_reason = sc.id
         LEFT JOIN system.sys_employee se ON fd.created_by = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id and gender.is_active = TRUE AND gender.is_deleted = FALSE
WHERE fd.id = :#{#discountId}
    """, nativeQuery = true
    )
    fun getDataPrintDiscount(discountId: UUID?): DiscountPrintRes

    @Query(
        """
       SELECT fa.id                                                         AS feeAdvanceId,
       fa.advance_no                                                 AS advanceNo,
       hp.code                                                       AS customerCode,
       CASE
           WHEN fa.register_id IS NOT NULL THEN hr.code
           WHEN fa.service_combo_customer_id IS NOT NULL THEN scc.contract_number
       END                                                           AS registerCode,
       hp.full_name                                                  AS customerName,
       gender.name                                                   AS gender,
       (EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth)          AS age,
       hp.full_address                                               AS fullAddress,
       fa.fee_advance                                                AS feeAdvance,
       sc.name                                                       AS feeAdvanceReason,
       fa.fee_advance_time                                           AS feeAdvanceTime,
       ss.name                                                       AS siteName,
       ss.full_add                                                   AS siteAddress,
       ss.phone_number                                               AS sitePhone,
       ss.email                                                      AS siteEmail,
       ss.fax_number                                                 AS siteFax,
       se.full_name                                                  AS createdBy
FROM hms.fee_advance fa
         LEFT JOIN hms.patient hp ON fa.patient_id = hp.id
         LEFT JOIN hms.register hr ON fa.register_id = hr.id
         LEFT JOIN hms.service_combo_customer scc ON fa.service_combo_customer_id = scc.id
         LEFT JOIN system.sys_site ss ON fa.site_id = ss.id
         LEFT JOIN system.sys_category sc ON fa.fee_advance_reason = sc.id
         LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                  AND gender.is_active = TRUE
                  AND gender.is_deleted = FALSE
WHERE fa.id = :#{#feeAdvanceId}
    """, nativeQuery = true
    )
    fun getDataPrintFeeAdvance(feeAdvanceId: UUID?): FeeAdvancePrintRes
}