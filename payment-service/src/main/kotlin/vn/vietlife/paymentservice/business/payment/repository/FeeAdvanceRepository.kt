package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.response.FeeAdvanceResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeAdvance
import java.math.BigDecimal
import java.util.*

@Repository
interface FeeAdvanceRepository : JpaRepository<HmsFeeAdvance, UUID> {

    @Query(
        """
    SELECT 
        fa.id                AS id,
        sc.name              AS feeAdvanceReason,
        fa.advance_no        AS advanceNo,
        fa.fee_advance       AS feeAdvance,
        fa.fee_advance_time  AS feeAdvanceTime,
        se.full_name         AS fullName,
        fa.fee_advance_status AS feeAdvanceStatus,
        fa.fee_advance_no    AS feeAdvanceNo
    FROM hms.fee_advance fa
             LEFT JOIN system.sys_category sc ON fa.fee_advance_reason = sc.id
             LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
    WHERE fa.patient_id = :patientId
    AND fa.is_active = TRUE
    AND fa.is_deleted = FALSE
      AND (
            (:registerId IS NOT NULL AND fa.register_id = :registerId)
         OR (:serviceComboCustomerId IS NOT NULL AND fa.service_combo_customer_id = :serviceComboCustomerId)
      )
    """,
        nativeQuery = true
    )
    fun getLstFeeAdvance(
        patientId: UUID,
        registerId: UUID?,
        serviceComboCustomerId: UUID?,
        pageable: Pageable
    ): Page<FeeAdvanceResponse>


    @Query(
        """
        SELECT COALESCE(
           SUM((rs.price + COALESCE(rs.additional_fee, 0)) * rs.quantity),
           0
       ) AS total_amount
        FROM hms.register_service rs
        WHERE rs.is_active = TRUE
        AND rs.is_deleted = FALSE
        AND rs.patient_id = :patientId
        AND rs.register_id = :registerId
    """, nativeQuery = true
    )
    fun getTotalPayment(patientId: UUID, registerId: UUID): BigDecimal?
}