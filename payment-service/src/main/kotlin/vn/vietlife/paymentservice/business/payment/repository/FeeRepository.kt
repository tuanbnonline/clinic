package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponseSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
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
AND (hrs.fee_status IS NULL)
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

    @Query(
        value = """
        SELECT hr.code          AS registerCode,
       hp.code          AS customerCode,
       hp.id            AS patientId,
       hp.full_name     AS customerName,
       hp.year_of_birth AS yearOfBirth,
       hr.request_type  AS requestType,
       hr.id            AS registerId,
       CASE
           WHEN cc.id IS NOT NULL THEN cc.price_sell -- Nếu có combo, lấy giá combo
           ELSE rs.sum_pay -- Nếu không, lấy tổng tiền dịch vụ
           END          AS amountWaiting,
       hr.register_date AS receptionDate,
       CASE
           WHEN cc.id IS NOT NULL THEN 'thu gói'
           ELSE 'thu phí dịch vụ'
           END          AS revenueType
FROM hms.his_patient hp
         LEFT JOIN hms.his_register hr ON hp.id = hr.patient_id
         LEFT JOIN (SELECT hrs.register_id,
                           SUM(hrs.price * hrs.quantity) AS sum_pay
                    FROM hms.his_register_service hrs
                    WHERE hrs.is_deleted = FALSE
                      AND (hrs.fee_status IS NULL)
                    GROUP BY hrs.register_id) rs ON rs.register_id = hr.id
         LEFT JOIN hms.service_customer_combo cc ON hp.id = cc.customer_id
    AND cc.is_deleted = FALSE
    AND cc.is_active = FALSE
    AND cc.price_sell IS NOT NULL
WHERE hp.is_deleted = FALSE AND hr.is_active = TRUE AND hr.is_deleted = FALSE 
  AND (
    cc.id IS NOT NULL OR
    hp.id NOT IN (SELECT DISTINCT cc2.customer_id
                  FROM hms.service_customer_combo cc2
                  WHERE cc2.is_deleted = false
                    AND cc2.is_active = false
                    AND cc2.price_sell IS NOT NULL)
    )
    AND (coalesce(:#{#searchModel.customerCode},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.customerCode}),'%')) 
    AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hr.code) like concat('%',lower(:#{#searchModel.registerCode}),'%')) 
    AND (coalesce(:#{#searchModel.customerName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.customerName}),'%'))
    AND (coalesce(:#{#searchModel.acceptFromDate}, null) IS NULL OR hr.register_date >= TO_TIMESTAMP(:#{#searchModel.acceptFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
    AND (coalesce(:#{#searchModel.acceptToDate}, null) IS NULL OR hr.register_date <= TO_TIMESTAMP(:#{#searchModel.acceptToDate}, 'YYYY-MM-DD HH24:MI:SS'))
    AND (
        CASE
            -- Ép kiểu tham số thành TEXT để PostgreSQL có thể suy luận kiểu
            WHEN CAST(:#{#searchModel.revenueType} AS TEXT) IS NULL OR CAST(:#{#searchModel.revenueType} AS TEXT) = '' THEN TRUE
            ELSE
                -- So sánh trực tiếp chuỗi revenueType được tạo ra với tham số đã ép kiểu
                lower(CASE WHEN cc.id IS NOT NULL THEN 'thu gói' ELSE 'thu phí dịch vụ' END) =
                lower(CAST(:#{#searchModel.revenueType} AS TEXT))
        END
    )
    AND (
        CASE
            WHEN CAST(:#{#searchModel.requestType} AS NUMERIC) IS NULL THEN TRUE  -- Ép kiểu tham số thành NUMERIC
            WHEN CAST(:#{#searchModel.requestType} AS NUMERIC) = 0 THEN TRUE      -- Ép kiểu tham số thành NUMERIC
            ELSE hr.request_type = CAST(:#{#searchModel.requestType} AS NUMERIC)  -- Ép kiểu tham số thành NUMERIC
        END
    )
ORDER BY customerCode ASC ;
    """,
        nativeQuery = true
    )
    fun search(searchModel: TransactionHistorySearchModel?, pageable: Pageable): Page<FeeResponseSearchDataModel>

}