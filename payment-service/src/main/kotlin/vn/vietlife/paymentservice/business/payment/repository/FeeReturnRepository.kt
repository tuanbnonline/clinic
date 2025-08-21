package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeReturnSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeReturn
import java.util.*

interface FeeReturnRepository : JpaRepository<HmsFeeReturn, UUID> {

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
FROM hms.fee_return fr
         LEFT JOIN
     system.sys_category sc ON fr.fee_return_reason = sc.id
         LEFT JOIN
     system.sys_category sc1 ON fr.type_return = sc1.id
         LEFT JOIN
     system.sys_user su ON fr.employee_id = su.id
         LEFT JOIN
     system.sys_employee se ON su.employee_id = se.id
WHERE fr.patient_id = :patientId
  AND fr.register_id = :registerId
    """, nativeQuery = true
    )
    fun getLstFRByPatientIdAndRegisterId(patientId: UUID, registerId: UUID): List<FeeReturnResponse>

    @Query(
        value = """
       SELECT fr.id         AS feeReturnId,
       hp.full_name         AS customerName,
       fr.return_no         AS returnNo,
       fr.fee_return        AS feeReturn,
       fr.fee_return_reason AS feeReturnReason,
       fr.type_return       AS typeReturn,
       se.full_name         AS employee

FROM hms.fee_return fr
         LEFT JOIN hms.patient hp ON fr.patient_id = hp.id
         LEFT JOIN hms.register hr ON fr.register_id = hr.id
         LEFT JOIN
     system.sys_employee se ON fr.employee_id = se.id
WHERE fr.is_active = TRUE
  AND fr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND (COALESCE(:#{#searchModel.returnNo}, NULL) IS NULL or
       LOWER(UNACCENT(fr.return_no)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.returnNo}, '%')))
  AND (COALESCE(:#{#searchModel.returnFromDate}, NULL) IS NULL OR fr.fee_return_time >= TO_TIMESTAMP(:#{#searchModel.returnFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (COALESCE(:#{#searchModel.returnToDate}, NULL) IS NULL OR fr.fee_return_time <= TO_TIMESTAMP(:#{#searchModel.returnToDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (COALESCE(:#{#searchModel.customerCode}, NULL) IS NULL or
       LOWER(UNACCENT(hp.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.customerCode}, '%')))
  AND (COALESCE(:#{#searchModel.customerName}, NULL) IS NULL or
       LOWER(UNACCENT(hp.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.customerName}, '%')))
  AND (COALESCE(:#{#searchModel.typeReturn}, NULL) IS NULL OR fr.type_return = :#{#searchModel.typeReturn})
  AND (COALESCE(:#{#searchModel.requestType}, NULL) IS NULL OR hr.request_type = :#{#searchModel.requestType})
ORDER BY fr.fee_return_time DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: FeeReturnSearchModel, pageable: Pageable): Page<FeeReturnSearchDataModel>
}