package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn

interface FeeReturnRepository : JpaRepository<HmsFeeReturn, Long>  {

    @Query(
        """
        SELECT fr.id              AS id,
       fr.return_no       AS returnNo,
       fr.fee_return      AS feeReturn,
       fr.fee_return_no   AS feeReturnNo,
       sc.name            AS feeReturnReason,
       fr.fee_return_time AS feeReturnTime,
       se.full_name       AS fullName,
       sc1.name           AS typeReturn
FROM hms.hms_fee_return fr
         LEFT JOIN
     system.sys_category sc ON fr.fee_return_reason = sc.id
         LEFT JOIN
     system.sys_category sc1 ON fr.type_return = sc1.id
         LEFT JOIN
     system.sys_employee se ON fr.employee_id = se.id
WHERE fr.patient_id = :patientId
  AND fr.register_id = :registerId
    """, nativeQuery = true
    )
    fun getLstFRByPatientIdAndRegisterId(patientId: Long, registerId: Long): List<FeeReturnResponse>
}