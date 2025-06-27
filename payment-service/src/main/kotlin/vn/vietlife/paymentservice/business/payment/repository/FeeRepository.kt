package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponseSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterCompletePaymentSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.entity.Fee
import java.util.*

@Repository
interface FeeRepository : JpaRepository<Fee, Long> {

    @Query(
        """
        WITH discount_total AS (SELECT fdd.discount_item AS register_service_id,
                               SUM(fdd.discount) AS total_discount
                        FROM hms.hms_fee_discount fd
                                 JOIN hms.hms_fee_discount_detail fdd ON fd.id = fdd.discount_id
                        GROUP BY fdd.discount_item)

SELECT hrs.id                                                      AS registerServiceId,
       ss.name                                                     AS serviceName,
       sc.name                                                     AS priceType,
       hrs.is_combo                                                AS combo,
       hrs.price                                                   AS price,
       hrs.quantity                                                AS quantity,
       hrs.price * hrs.quantity                                    AS intoMoney,
       COALESCE(dt.total_discount, 0)                              AS discount,
       (hrs.price * hrs.quantity - COALESCE(dt.total_discount, 0)) AS costAfter,
       hrs.status                                                  AS status,
       hrs.fee_status                                              AS feeStatus,
       hr.id                                                       AS registerId,
       hp.id                                                       AS patientId,
       hr.code                                                     AS registerCode,
       hr.register_type                                            AS registerType
FROM hms.his_register_service hrs
         JOIN hms.his_register hr ON hrs.register_id = hr.id
         JOIN hms.his_patient hp ON hrs.patient_id = hp.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
         LEFT JOIN system.sys_category sc ON hrs.type_price_id = sc.id
         LEFT JOIN discount_total dt ON hrs.id = dt.register_service_id
WHERE hr.id = :registerId
  AND hp.is_deleted = FALSE
  AND hp.is_active = TRUE
  AND hrs.is_combo = FALSE
  AND hrs.is_active = TRUE
  AND hrs.is_deleted = FALSE
  AND hr.is_deleted = FALSE
  AND hr.is_active = TRUE
AND (
      :statusPayment = TRUE OR (hrs.fee_status IS NULL OR hrs.fee_status = 0)
  )
AND (hrs.status IS NULL OR hrs.status = 0 OR hrs.status = 1)

    """, nativeQuery = true
    )
    fun getLstRSForPayment(registerId: Long, statusPayment: Boolean, pageable: Pageable): Page<RegisterServiceResponse>

    @Query(
        """
SELECT hf.id          AS feeId,
       hf.fee_number AS feeNumber
FROM hms.hms_fee hf
WHERE hf.is_deleted = FALSE
  AND hf.is_active = TRUE
  AND hf.is_cancel is NULL OR hf.is_cancel = FALSE
  AND hf.register_id = :registerId
    """, nativeQuery = true
    )
    fun findByRegisterId(registerId: Long): List<FeeResponse>

    @Query(
        value = """
        SELECT hp.code              AS customerCode,
       hr.code              AS registerCode,
       hp.full_name         AS customerName,
       hp.year_of_birth     AS yearOfBirth,
       hp.id                AS patientId,
       hf.fee_date          AS feeDate,
       hf.fee_type          AS feeType,
       hf.fee_payment_total AS feePaymentTotal,
       hf.fee_number        AS feeNumber,
       hr.id                AS registerId,
       hf.id                AS feeId

FROM hms.hms_fee hf
         LEFT JOIN hms.his_register hr ON hf.register_id = hr.id
         LEFT JOIN hms.his_patient hp ON hr.patient_id = hp.id

WHERE hf.is_active = TRUE
  AND hf.is_deleted = FALSE
  AND hr.is_active = TRUE
  AND hr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND
(coalesce(:#{#searchModel.customerCode}, null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
AND
(coalesce(:#{#searchModel.registerCode}, null) is null or lower(hr.code) like concat('%',lower(:#{#searchModel.registerCode}),'%'))
AND
(coalesce(:#{#searchModel.customerName}, null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.customerName}),'%'))
AND
(coalesce(:#{#searchModel.acceptFromDate}, null) IS NULL OR hr.register_date >= TO_TIMESTAMP(:#{#searchModel.acceptFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
AND
(coalesce(:#{#searchModel.acceptToDate}, null) IS NULL OR hr.register_date <= TO_TIMESTAMP(:#{#searchModel.acceptToDate}, 'YYYY-MM-DD HH24:MI:SS')) 
AND (coalesce(:#{#searchModel.registerTypeId}, null) IS NULL OR hf.register_type_id = :#{#searchModel.registerTypeId})
AND (coalesce(:#{#searchModel.paymentMethodId}, null) IS NULL OR hf.fee_payment_method_id = :#{#searchModel.paymentMethodId})
AND
(coalesce(:#{#searchModel.transactionFromDate}, null) IS NULL OR hf.created_at >= TO_TIMESTAMP(:#{#searchModel.transactionFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
AND
(coalesce(:#{#searchModel.transactionToDate}, null) IS NULL OR hf.created_at <= TO_TIMESTAMP(:#{#searchModel.transactionToDate}, 'YYYY-MM-DD HH24:MI:SS')) 
ORDER BY feeId DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: TransactionHistorySearchModel?, pageable: Pageable): Page<FeeResponseSearchDataModel>

    override fun findById(id: Long): Optional<Fee>

    @Query(
        value = """
        SELECT hf.id                AS feeId,
       hf.fee_number        AS feeNumber,
       hr.code              AS registerCode,
       hp.full_name         AS customerName,
       hp.year_of_birth     AS yearOfBirth,
       hp.gender            AS gender,
       hf.fee_payment_total AS feePaymentTotal,
       hf.fee_date          AS feeDate,
       hf.fee_type          AS feeType,
       hr.status            AS registerStatus,
       hf.fee_payment_emp   AS feePaymentEmp

FROM hms.hms_fee hf
         LEFT JOIN hms.his_register hr ON hf.register_id = hr.id
         LEFT JOIN hms.his_patient hp ON hr.patient_id = hp.id

WHERE hf.is_active = TRUE
  AND hf.is_deleted = FALSE
  AND hr.is_active = TRUE
  AND hr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
    AND (coalesce(:#{#searchModel.vnInsNum}, null) is null or
       lower(hr.vn_ins_num) like concat('%', lower(:#{#searchModel.vnInsNum}), '%'))
  AND (coalesce(:#{#searchModel.gender}, null) IS NULL OR hp.gender = :#{#searchModel.gender})
  AND (coalesce(:#{#searchModel.registerCode}, null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
  AND (coalesce(:#{#searchModel.customerName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.customerName}), '%'))
  AND (coalesce(:#{#searchModel.paymentFromDate}, null) IS NULL OR hf.fee_time >= TO_TIMESTAMP(:#{#searchModel.paymentFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.paymentToDate}, null) IS NULL OR hf.fee_time <= TO_TIMESTAMP(:#{#searchModel.paymentToDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.registerType}, null) IS NULL OR hf.register_type_id = :#{#searchModel.registerType})
AND (coalesce(:#{#searchModel.feeEmp}, null) IS NULL OR hf.fee_emp = :#{#searchModel.feeEmp})

ORDER BY feeId DESC;
    """,
        nativeQuery = true
    )
    fun searchFeeComplete(searchModel: RegisterCompletePaymentSearchModel?, pageable: Pageable): Page<RegisterCompletePaymentSearchDataModel>

    fun findByRegisterIdAndPid(registerId: Long, pid: Long): Optional<Fee>
}