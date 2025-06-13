package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.entity.HmsFee

@Repository
interface FeeRepository : JpaRepository<HmsFee, Long> {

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
       hrs.is_combo                                                AS isCombo,
       hrs.price                                                   AS price,
       hrs.quantity                                                AS quantity,
       hrs.price * hrs.quantity                                    AS intoMoney,
       COALESCE(dt.total_discount, 0)                              AS discount,
       (hrs.price * hrs.quantity - COALESCE(dt.total_discount, 0)) AS costAfter,
       hrs.status                                                  AS status,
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
AND hrs.status = 1
    """, nativeQuery = true
    )
    fun getLstRSForPayment(registerId: Long): List<RegisterServiceResponse>

    @Query(
        """
SELECT hf.id          AS feeId,
       hf.fee_number AS feeNumber
FROM hms.hms_fee hf
WHERE hf.is_deleted = FALSE
  AND hf.is_active = TRUE
  AND hf.register_id = :registerId
    """, nativeQuery = true
    )
    fun findByRegisterId(registerId: Long): List<FeeResponse>

    @Query(
        """
SELECT hf.id          AS feeId,
       hf.fee_number AS feeNumber
FROM hms.hms_fee hf
WHERE hf.is_deleted = FALSE
  AND hf.is_active = TRUE
  AND hf.register_id = :registerId
    """, nativeQuery = true
    )
    fun findByFeeId(feeId: Long): List<FeeDetailResponse>

}