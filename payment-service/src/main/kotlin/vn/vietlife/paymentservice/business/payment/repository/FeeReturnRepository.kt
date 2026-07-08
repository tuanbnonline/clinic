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
           sc1.name           AS typeReturn,
           fee_return_method.name AS feeReturnMethod
    FROM hms.fee_return fr
             LEFT JOIN system.sys_category sc ON fr.fee_return_reason = sc.id
             LEFT JOIN system.sys_category sc1 ON fr.type_return = sc1.id
             LEFT JOIN system.sys_category fee_return_method ON fr.fee_return_method = fee_return_method.id
             LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
    WHERE fr.patient_id = :patientId
    AND fr.is_active = TRUE 
    AND fr.is_deleted = FALSE
      AND (
            (:registerId IS NOT NULL AND fr.register_id = :registerId)
         OR (:registerId IS NULL AND :serviceComboCustomerId IS NOT NULL AND fr.service_combo_customer_id = :serviceComboCustomerId)
      )
    """,
        nativeQuery = true
    )
    fun getAllByRegisterIdOrServiceComboCustomerId(
        patientId: UUID,
        registerId: UUID?,
        serviceComboCustomerId: UUID?
    ): List<FeeReturnResponse>?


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
     system.sys_employee se ON fr.employee_id = se.id
WHERE fr.patient_id = :patientId
  -- QC-CRUD #5: query cũ tham chiếu :registerId không có trong tham số method
  -- và bỏ quên serviceComboCustomerId/siteId -> 500 "No argument for named parameter"
  AND fr.service_combo_customer_id = :serviceComboCustomerId
  AND (cast(:siteId as uuid) IS NULL OR fr.site_id = cast(:siteId as uuid))
  AND fr.is_active = TRUE
  AND fr.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun getFeeReturnByCombo(patientId: UUID, serviceComboCustomerId: UUID?, siteId: UUID?): List<FeeReturnResponse>?

    @Query(
        value = """
       SELECT fr.id         AS feeReturnId,
       hp.full_name         AS customerName,
       fr.return_no         AS returnNo,
       fr.fee_return        AS feeReturn,
       fr.fee_return_reason AS feeReturnReason,
       fr.type_return       AS typeReturn,
       se.full_name         AS employee,
       fee_return_method.name   AS feeReturnMethod,
       type_return.name   AS typeReturnName,
       reason_return.name   AS reasonReturnName

FROM hms.fee_return fr
         LEFT JOIN hms.patient hp ON fr.patient_id = hp.id
         LEFT JOIN hms.register hr ON fr.register_id = hr.id
         LEFT JOIN
     system.sys_employee se ON fr.employee_id = se.id
     LEFT JOIN system.sys_category fee_return_method ON fr.fee_return_method = fee_return_method.id
     LEFT JOIN system.sys_category type_return ON fr.type_return = type_return.id
     LEFT JOIN system.sys_category reason_return ON fr.fee_return_reason = reason_return.id
WHERE fr.is_active = TRUE
  AND fr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
    AND fr.site_id = :siteId
  AND (coalesce(:#{#searchModel.returnNo}, null) is null or
       lower(fr.return_no) like concat('%', lower(:#{#searchModel.returnNo}), '%'))
  AND (coalesce(:#{#searchModel.returnFromDate}, null) IS NULL
            OR fr.fee_return_time >= TO_TIMESTAMP(:#{#searchModel.returnFromDate}, 'YYYY-MM-DD')  
       )
  AND (coalesce(:#{#searchModel.returnToDate}, null) IS NULL
            OR fr.fee_return_time < TO_TIMESTAMP(:#{#searchModel.returnToDate}, 'YYYY-MM-DD') + interval '1 day'
       )
  AND (coalesce(:#{#searchModel.customerCode}, null) is null or
       lower(hp.code) like concat('%', lower(:#{#searchModel.customerCode}), '%'))
  AND (coalesce(:#{#searchModel.employeeName}, null) is null or
       lower(se.full_name) like concat('%', lower(:#{#searchModel.employeeName}), '%'))
  AND (coalesce(:#{#searchModel.customerName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.customerName}), '%'))
  AND (coalesce(:#{#searchModel.typeReturn}, null) IS NULL OR fr.type_return = :#{#searchModel.typeReturn})
  AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR hr.request_type = :#{#searchModel.requestType})
ORDER BY fr.fee_return_time DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: FeeReturnSearchModel, siteId: UUID?, pageable: Pageable): Page<FeeReturnSearchDataModel>
}