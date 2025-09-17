package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paymentservice.business.payment.dto.response.CancelReturn
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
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
}