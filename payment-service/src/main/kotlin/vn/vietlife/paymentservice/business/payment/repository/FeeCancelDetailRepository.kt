package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCancelResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancelDetail
import java.util.*

@Repository
interface FeeCancelDetailRepository : JpaRepository<HmsFeeCancelDetail, UUID> {

    @Query(
        """
        SELECT fcd.id       AS cancelDetailId,
       se2.full_name        AS employeeFee,
       f.fee_number         AS feeNumber,
       fc.fee_cancel_time   AS feeCancelTime,
       fc.cancel_no         AS cancelNo,
       se1.full_name        AS employeeCancel,
       fc.fee_cancel        AS feeCancel,
       fc.fee_cancel_reason AS feeCancelReason,
       ss.name              AS serviceName,
       fc.note              AS note
FROM hms.fee_cancel_detail fcd
         LEFT JOIN
     hms.fee_cancel fc ON fcd.cancel_id = fc.id
         LEFT JOIN
     hms.fee f ON fc.fee_cancel_ref = f.id
         LEFT JOIN
     system.sys_employee se1 ON fc.employee_id = se1.id
         LEFT JOIN
     system.sys_employee se2 ON f.fee_payment_emp = se2.id
         LEFT JOIN hms.register_service rs
                   ON fcd.cancel_item = rs.id
         LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
WHERE fc.register_id = :registerId
AND fcd.is_deleted = FALSE AND fcd.is_active = TRUE 
AND fc.is_deleted = FALSE AND fc.is_active = TRUE 
AND rs.is_deleted = FALSE AND rs.is_active = TRUE
    """, nativeQuery = true
    )
    fun getLstFeeCancelByRegisterId(registerId: UUID, pageable: Pageable): Page<FeeCancelResponse>

    @Query(
        """
       SELECT fcd.id               AS cancelDetailId,
       se2.full_name        AS employeeFee,
       f.fee_number         AS feeNumber,
       fc.fee_cancel_time   AS feeCancelTime,
       fc.cancel_no         AS cancelNo,
       se1.full_name        AS employeeCancel,
       fc.fee_cancel        AS feeCancel,
       fc.fee_cancel_reason AS feeCancelReason,
       sc.name              AS serviceName,
       fc.note              AS note
FROM hms.fee_cancel_detail fcd
         LEFT JOIN
     hms.fee_cancel fc ON fcd.cancel_id = fc.id
         LEFT JOIN
     hms.fee f ON fc.fee_cancel_ref = f.id
         LEFT JOIN
     system.sys_employee se1 ON fc.employee_id = se1.id
         LEFT JOIN
     system.sys_employee se2 ON f.fee_payment_emp = se2.id
         LEFT JOIN system.sys_category sc
                   ON fcd.cancel_item = sc.id
WHERE f.service_combo_customer_id = :serviceComboCustomerId
    """, nativeQuery = true
    )
    fun getFeeCancelByCombo(serviceComboCustomerId: UUID, pageable: Pageable): Page<FeeCancelResponse>

    @Query(
        """
       SELECT fcd.*
    FROM hms.fee_cancel_detail fcd
             LEFT JOIN hms.fee_cancel fc ON fcd.cancel_id = fc.id
    WHERE fc.is_deleted = FALSE
      AND fc.is_active = TRUE
      AND fc.patient_id = :patientId
      AND (:registerId IS NULL OR fc.register_id = :registerId)
      AND (:serviceComboCustomerId IS NULL OR fcd.cancel_item = :serviceComboCustomerId)
    """, nativeQuery = true
    )

    fun getLstFeeCancelDetail(patientId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): List<HmsFeeCancelDetail>
}