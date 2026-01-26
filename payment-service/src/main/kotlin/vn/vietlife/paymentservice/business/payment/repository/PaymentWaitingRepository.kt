package vn.vietlife.paymentservice.business.payment.repository


import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.PatientInforResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.entity.Fee
import java.util.*

@Repository
interface PaymentWaitingRepository : JpaRepository<Fee, UUID> {

    @Query(
        value = """
       WITH all_data AS (
    -- Dữ liệu từ register
    SELECT hr.code                       AS registerCode,
       hp.code                       AS customerCode,
       hp.id                         AS patientId,
       hp.full_name                  AS customerName,
       hp.year_of_birth              AS yearOfBirth,
       hr.request_type               AS requestType,
       hr.id                         AS registerId,
       NULL::uuid                    AS serviceComboCustomerId,
       SUM((hrs.price + COALESCE(hrs.additional_fee, 0)) * hrs.quantity) AS amountWaiting,
       hr.register_date              AS receptionDate,
       'Thu phí dịch vụ'             AS revenueType,
       hr.site_id                    AS siteId
FROM hms.register_service hrs
         JOIN hms.register hr ON hrs.register_id = hr.id
         JOIN hms.patient hp ON hr.patient_id = hp.id
WHERE hp.is_deleted = FALSE
  AND hr.is_active = TRUE
  AND hr.is_deleted = FALSE
  AND hrs.is_deleted = FALSE
  AND (hrs.fee_status IS NULL OR hrs.fee_status = cast(:#{#registerPaymentStatusUnPaid.name} as hms.fee_status ))
GROUP BY hr.code,
         hp.code,
         hp.id,
         hp.full_name,
         hp.year_of_birth,
         hr.request_type,
         hr.id,
         hr.register_date,
         hr.site_id

    UNION ALL

    -- Dữ liệu từ service_combo_customer
    SELECT DISTINCT
    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.code END         AS registerCode,
    hp.code                                                            AS customerCode,
    hp.id                                                              AS patientId,
    hp.full_name                                                       AS customerName,
    hp.year_of_birth                                                   AS yearOfBirth,
    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.request_type END AS requestType,
    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.id END           AS registerId,
    cc.id                                                              AS serviceComboCustomerId,
    CASE
        WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN cc.price_sell
        WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusPaid.name} as hms.customer_payment_status ) THEN (
            SELECT SUM(
                CASE
                    WHEN rs.is_combo = TRUE THEN 0
                    ELSE rs.price * rs.quantity
                END
            )
            FROM hms.register_service rs
            WHERE rs.combo_id = cc.id
              AND rs.register_id = hr.id
              AND rs.is_deleted = FALSE
        )
        ELSE 0
    END                                                               AS amountWaiting,
    cc.contract_time                                                  AS receptionDate,
    'Thu gói'                                                         AS revenueType,
    cc.site_id                                                        AS siteId

FROM hms.patient hp
JOIN hms.service_combo_customer cc ON cc.customer_id = hp.id

-- Chỉ join nếu đã phát sinh hồ sơ
LEFT JOIN hms.register hr ON hr.patient_id = hp.id
    AND hr.is_deleted = FALSE
    AND hr.is_active = TRUE

WHERE hp.is_deleted = FALSE
  AND cc.is_deleted = FALSE
  AND cc.is_active = TRUE
  AND cc.active_time < CURRENT_TIMESTAMP
  AND cc.expire_time > CURRENT_TIMESTAMP
  AND cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ))
SELECT *
FROM all_data
       WHERE 1=1
         AND (coalesce(:#{#searchModel.customerCode}, null) IS NULL OR lower(customerCode) LIKE concat('%', lower(:#{#searchModel.customerCode}), '%'))
         AND (coalesce(:#{#searchModel.registerCode}, null) IS NULL OR lower(registerCode) LIKE concat('%', lower(:#{#searchModel.registerCode}), '%'))
         AND (coalesce(:#{#searchModel.customerName}, null) IS NULL OR lower(customerName) LIKE concat('%', lower(:#{#searchModel.customerName}), '%'))
         AND (
            coalesce(:#{#searchModel.acceptFromDate}, null) IS NULL
            OR receptionDate >= TO_TIMESTAMP(:#{#searchModel.acceptFromDate}, 'YYYY-MM-DD')  
            )
        AND (
            coalesce(:#{#searchModel.acceptToDate}, null) IS NULL
            OR receptionDate < TO_TIMESTAMP(:#{#searchModel.acceptToDate}, 'YYYY-MM-DD') + interval '1 day'
            )
         AND (coalesce(:#{#searchModel.revenueType}, null) IS NULL OR lower(revenueType) = lower(:#{#searchModel.revenueType}))
         AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR requestType = :#{#searchModel.requestType})
         AND (coalesce(:#{#siteId}, null) IS NULL OR siteId = :#{#siteId})
       ORDER BY receptionDate DESC 
    """,
        countQuery = """
       WITH all_data AS (
           -- Dữ liệu từ register
           SELECT hr.code            AS registerCode,
       hp.code                       AS customerCode,
       hp.id                         AS patientId,
       hp.full_name                  AS customerName,
       hp.year_of_birth              AS yearOfBirth,
       hr.request_type               AS requestType,
       hr.id                         AS registerId,
       NULL::uuid                    AS serviceComboCustomerId,
       SUM((hrs.price + COALESCE(hrs.additional_fee, 0)) * hrs.quantity) AS amountWaiting,
       hr.register_date              AS receptionDate,
       'Thu phí dịch vụ'             AS revenueType,
       hr.site_id                    AS siteId
FROM hms.register_service hrs
         JOIN hms.register hr ON hrs.register_id = hr.id
         JOIN hms.patient hp ON hr.patient_id = hp.id
WHERE hp.is_deleted = FALSE
  AND hr.is_active = TRUE
  AND hr.is_deleted = FALSE
  AND hrs.is_deleted = FALSE
  AND (hrs.fee_status IS NULL OR hrs.fee_status = cast(:#{#registerPaymentStatusUnPaid.name} as hms.fee_status ))
GROUP BY hr.code,
         hp.code,
         hp.id,
         hp.full_name,
         hp.year_of_birth,
         hr.request_type,
         hr.id,
         hr.register_date,
         hr.site_id

           UNION ALL

           -- Dữ liệu từ service_combo_customer
           SELECT DISTINCT
    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.code END         AS registerCode,
    hp.code                                                            AS customerCode,
    hp.id                                                              AS patientId,
    hp.full_name                                                       AS customerName,
    hp.year_of_birth                                                   AS yearOfBirth,
    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.request_type END AS requestType,
    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.id END           AS registerId,
    cc.id                                                              AS serviceComboCustomerId,
    CASE
        WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN cc.price_sell
        WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusPaid.name} as hms.customer_payment_status ) THEN (
            SELECT SUM(
                CASE
                    WHEN rs.is_combo = TRUE THEN 0
                    ELSE rs.price * rs.quantity
                END
            )
            FROM hms.register_service rs
            WHERE rs.combo_id = cc.id
              AND rs.register_id = hr.id
              AND rs.is_deleted = FALSE
        )
        ELSE 0
    END                                                               AS amountWaiting,
    cc.contract_time                                                  AS receptionDate,
    'Thu gói'                                                         AS revenueType,
    cc.site_id                                                        AS siteId

FROM hms.patient hp
JOIN hms.service_combo_customer cc ON cc.customer_id = hp.id

-- Chỉ join nếu đã phát sinh hồ sơ
LEFT JOIN hms.register hr ON hr.patient_id = hp.id
    AND hr.is_deleted = FALSE
    AND hr.is_active = TRUE

WHERE hp.is_deleted = FALSE
  AND cc.is_deleted = FALSE
  AND cc.is_active = TRUE
  AND cc.active_time < CURRENT_TIMESTAMP
  AND cc.expire_time > CURRENT_TIMESTAMP
  AND cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status )
       )
       SELECT COUNT(*)
       FROM all_data
       WHERE 1=1
         AND (coalesce(:#{#searchModel.customerCode}, null) IS NULL OR lower(customerCode) LIKE concat('%', lower(:#{#searchModel.customerCode}), '%'))
         AND (coalesce(:#{#searchModel.registerCode}, null) IS NULL OR lower(registerCode) LIKE concat('%', lower(:#{#searchModel.registerCode}), '%'))
         AND (coalesce(:#{#searchModel.customerName}, null) IS NULL OR lower(customerName) LIKE concat('%', lower(:#{#searchModel.customerName}), '%'))
         AND (
            coalesce(:#{#searchModel.acceptFromDate}, null) IS NULL
            OR receptionDate >= TO_TIMESTAMP(:#{#searchModel.acceptFromDate}, 'YYYY-MM-DD') 
            )
        AND (
            coalesce(:#{#searchModel.acceptToDate}, null) IS NULL
            OR receptionDate < TO_TIMESTAMP(:#{#searchModel.acceptToDate}, 'YYYY-MM-DD') + interval '1 day'
            )
         AND (coalesce(:#{#searchModel.revenueType}, null) IS NULL OR lower(revenueType) = lower(:#{#searchModel.revenueType}))
         AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR requestType = :#{#searchModel.requestType})
         AND (coalesce(:#{#siteId}, null) IS NULL OR siteId = :#{#siteId})

    """,
        nativeQuery = true
    )
    fun search(
        searchModel: PaymentWaitingRequestDTO?, siteId: UUID?, pageable: Pageable,
        statusCreated: RegisterServiceStatus = RegisterServiceStatus.CREATED,
        statusPending: RegisterServiceStatus = RegisterServiceStatus.PENDING_PAYMENT,
        registerPaymentStatusUnPaid: FeeStatus = FeeStatus.UNPAID,
        customerComboPaymentStatusUnPaid: CustomerPaymentStatus = CustomerPaymentStatus.UNPAID,
        customerComboPaymentStatusPaid: CustomerPaymentStatus = CustomerPaymentStatus.PAID,
    ): Page<PaymentWaitingResponse>

    @Query(
        """
        SELECT hp.code                                       AS customerCode,
       hp.full_name                                  AS customerName,
       hp.date_of_birth                              AS dateOfBirth,
       hp.full_address                               AS fullAddress,
       hp.id                                         AS patientId,
       hp.phone_number                               AS phoneNumber,
       hp.email                                      AS email,
       hp.id_num                                     AS idNum,
       COALESCE(hr.code, null)                       AS registerCode,
       COALESCE(hr.register_date, scc.contract_time) AS registerDate,
       COALESCE(se1.full_name, se2.full_name)        AS receptionStaff,
       COALESCE(sd1.name, sd2.name)                  AS roomDoctor,
       COALESCE(hr.is_insurance, null)              AS insurance,
       pi.id                                        AS patientInsuranceId,
       pi.brand                                     AS insuranceId
FROM hms.patient hp
         LEFT JOIN hms.register hr
                   ON hr.patient_id = hp.id
                       AND hr.id = :registerId
         LEFT JOIN system.sys_employee se1
                   ON hr.register_emp_id = se1.id
         LEFT JOIN system.sys_department sd1
                   ON se1.department_id = sd1.id
         LEFT JOIN hms.service_combo_customer scc
                   ON scc.customer_id = hp.id
                       AND scc.id = :serviceComboCustomerId
         LEFT JOIN system.sys_employee se2
                   ON scc.employee_id = se2.id
         LEFT JOIN system.sys_department sd2
                   ON se2.department_id = sd2.id
         LEFT JOIN hms.patient_insurance pi
                   ON hp.id = pi.patient_id
                       AND pi.register_id = :registerId
WHERE hp.id = :patientId
    """, nativeQuery = true
    )
    fun findInforPatient(patientId: UUID?, registerId: UUID?, serviceComboCustomerId: UUID?): PatientInforResponse

    @Query(
        """
        SELECT
    -- LIỆT KÊ TƯỜNG MINH TẤT CẢ CÁC CỘT TỪ register_service VỚI ALIAS KHỚP DTO
    hrs.id              AS id,
    hrs.site_id         AS siteId,
    hrs.reg_num         AS regNum,
    hrs.patient_id      AS patientId,
    hrs.register_id     AS registerId,
    hrs.exam_id         AS examId,
    hrs.register_order_number AS serviceDocNum,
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
    hrs.fee_id          AS feeId
FROM hms.register_service hrs
LEFT JOIN
     system.sys_service ss ON hrs.service_id = ss.id
WHERE hrs.patient_id = :patientId
    """, nativeQuery = true
    )
    fun getLstRegisterServiceByPatientId(patientId: UUID): List<RegisterServiceResponse>

}