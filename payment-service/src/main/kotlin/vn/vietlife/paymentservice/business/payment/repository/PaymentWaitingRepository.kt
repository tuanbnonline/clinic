package vn.vietlife.paymentservice.business.payment.repository


import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.PatientInforResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.entity.Fee

@Repository
interface PaymentWaitingRepository : JpaRepository<Fee, Long> {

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
                      AND (hrs.fee_status IS NULL OR hrs.fee_status = 0)
                      AND (hrs.status IS NULL OR hrs.status = 0 OR hrs.status = 1)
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
    fun search(searchModel: PaymentWaitingRequestDTO?, pageable: Pageable): Page<PaymentWaitingResponse>

    @Query(
        """
            SELECT distinct hr.code          AS registerCode,
                hp.code          AS customerCode,
                hp.full_name     AS customerName,
                hp.year_of_birth AS yearOfBirth,
                hr.register_date AS receptionDate,
                hp.full_address  AS fullAdress,
                hr.patient_id    AS patientId,
                hr.status        AS registerStatus,
                hr.id            AS registerId
            FROM hms.his_register hr
            LEFT JOIN hms.his_patient hp ON hp.id = hr.patient_id
            WHERE hr.id = :registerId
    """, nativeQuery = true
    )
    fun findInforPatientByRegisterId(registerId: Long?): PatientInforResponse


    @Query(
        """
        SELECT
    -- LIỆT KÊ TƯỜNG MINH TẤT CẢ CÁC CỘT TỪ his_register_service VỚI ALIAS KHỚP DTO
    hrs.id              AS id,
    hrs.site_id         AS siteId,
    hrs.reg_num         AS regNum,
    hrs.patient_id      AS patientId,
    hrs.register_id     AS registerId,
    hrs.exam_id         AS examId,
    hrs.service_doc_num AS serviceDocNum,
    hrs.service_type_id AS serviceTypeId,
    hrs.service_id      AS serviceId,
    hrs.type_price_id   AS typePriceId,
    hrs.price_id        AS priceId,
    hrs.price           AS price,
    hrs.quantity        AS quantity,
    hrs.cost            AS cost,
    hrs.is_pay_before   AS isPayBefore,
    hrs.is_combo        AS isCombo,
    hrs.combo_id        AS comboId,
    hrs.combo_price     AS comboPrice,
    hrs.is_cancel       AS isCancel,
    hrs.is_vn_ins       AS isVnIns,
    hrs.vn_ins_rate     AS vnInsRate,
    hrs.vn_ins_pay      AS vnInsPay,
    hrs.pay             AS pay,
    hrs.dept_order      AS deptOrder,
    hrs.user_order      AS userOrder,
    hrs.area_id         AS areaId,
    hrs.dept_service    AS deptService,
    hrs.user_service    AS userService,
    hrs.fee_id          AS feeId,
    ss.
FROM hms.his_register_service hrs
LEFT JOIN
     system.sys_service ss ON hrs.service_id = ss.id
WHERE hrs.patient_id = :patientId
    """, nativeQuery = true
    )
    fun getLstRegisterServiceByPatientId(patientId: Long): List<RegisterServiceResponse>

}