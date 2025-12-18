package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.response.CancelReturn
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCancelResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancel
import java.util.*

@Repository
interface FeeCancelRepository : JpaRepository<HmsFeeCancel, UUID> {

    @Query(
        """
SELECT fc.id                   AS id,
       fc.cancel_no            AS cancelNo,
       fc.fee_cancel           AS feeCancel,
       fc.type_cancel          AS typeCancel
FROM hms.fee_cancel fc
LEFT JOIN system.sys_category sc ON fc.type_cancel = sc.id
WHERE fc.is_deleted = FALSE
  AND fc.is_active = TRUE
  AND fc.patient_id = :patientId
  AND fc.register_id = :registerId
  AND sc.code = :typeCancel
    """, nativeQuery = true
    )
    fun getLstCancelForReturn(
        patientId: UUID?,
        registerId: UUID?,
        typeCancel: String?
    ): List<CancelReturn>

    @Query(
        """
SELECT fc.id                   AS id,
       fc.cancel_no            AS cancelNo,
       fc.fee_cancel           AS feeCancel,
       fc.type_cancel          AS typeCancel
FROM hms.fee_cancel fc
  JOIN system.sys_category sc ON fc.type_cancel = sc.id
  JOIN hms.fee f ON fc.fee_cancel_ref = f.id
WHERE fc.is_deleted = FALSE
  AND fc.is_active = TRUE
  AND f.is_cancel = TRUE
  AND fc.patient_id = :patientId
  AND f.service_combo_customer_id = :serviceComboCustomerId
  AND sc.code = :typeCancel
  AND fc.site_id = :siteId
    """, nativeQuery = true
    )
    fun getLstCancelForReturnCombo(
        patientId: UUID?,
        serviceComboCustomerId: UUID?,
        typeCancel: String?,
        siteId: UUID?
    ): List<CancelReturn>?

    @Query(
        """
SELECT
    fc.id                AS feeCancelId,
    se2.full_name        AS employeeFee,
    f.fee_number         AS feeNumber,
    fc.fee_cancel_time   AS feeCancelTime,
    fc.cancel_no         AS cancelNo,
    se1.full_name        AS employeeCancel,
    fc.fee_cancel        AS feeCancel,
    fc.fee_cancel_reason AS feeCancelReason,

    STRING_AGG(
        rn || '. ' || service_name,
        E'\n'
        ORDER BY rn
    ) AS serviceName,

    fc.note              AS note
FROM hms.fee_cancel fc
LEFT JOIN (
    /* 1️⃣ LẤY DANH SÁCH DỊCH VỤ KHÔNG TRÙNG */
    SELECT
        cancel_id,
        service_name,
        ROW_NUMBER() OVER (
            PARTITION BY cancel_id
            ORDER BY service_name
        ) AS rn
    FROM (
        SELECT DISTINCT
            fcd.cancel_id,
            ss.name AS service_name
        FROM hms.fee_cancel_detail fcd
        JOIN hms.register_service rs
             ON fcd.cancel_item = rs.id
            AND rs.is_deleted = FALSE
            AND rs.is_active = TRUE
        JOIN system.sys_service ss
             ON rs.service_id = ss.id
        WHERE fcd.is_deleted = FALSE
          AND fcd.is_active = TRUE
    ) x
) srv
    ON srv.cancel_id = fc.id
LEFT JOIN hms.fee f
       ON fc.fee_cancel_ref = f.id
LEFT JOIN system.sys_employee se1
       ON fc.employee_id = se1.id
LEFT JOIN system.sys_employee se2
       ON f.fee_payment_emp = se2.id
WHERE fc.register_id = :registerId
  AND fc.is_deleted = FALSE
  AND fc.is_active = TRUE
GROUP BY
    fc.id,
    se2.full_name,
    f.fee_number,
    fc.fee_cancel_time,
    fc.cancel_no,
    se1.full_name,
    fc.fee_cancel,
    fc.fee_cancel_reason,
    fc.note
    """, nativeQuery = true
    )
    fun getLstFeeCancelByRegisterId(registerId: UUID?, pageable: Pageable): Page<FeeCancelResponse>
}