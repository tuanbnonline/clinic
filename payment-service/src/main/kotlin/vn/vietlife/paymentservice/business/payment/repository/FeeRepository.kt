package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.payment.FeeCashOtherType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.core.constant.payment.FeeTypeExpense
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.SearchMedicalHistoryFeeRequest
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.*
import vn.vietlife.paymentservice.business.payment.entity.Fee
import java.time.LocalDate
import java.util.*

@Repository
interface FeeRepository : JpaRepository<Fee, UUID>, FeeRepositoryCustom {

//    @Query(
//        """
//    SELECT hrs.id                     AS serviceId,
//       ss.name                    AS serviceName,
//       sc.name                    AS priceType,
//       hrs.is_combo               AS combo,
//       hrs.price                  AS price,
//       hrs.quantity               AS quantity,
//       ((hrs.price + COALESCE(hrs.additional_fee, 0)) * hrs.quantity)   AS intoMoney,
//       COALESCE(hrs.additional_fee, 0)   AS additionalFee,
//       (hrs.price * hrs.quantity) AS costAfter,
//       hrs.status                 AS status,
//       hrs.fee_status             AS feeStatus,
//       hr.id                      AS registerId,
//       hp.id                      AS patientId,
//       hr.code                    AS registerCode,
//       hr.register_type           AS registerType,
//       hrs.combo_id               AS comboId,
//       hrs.service_id             AS sId,
//       hrs.type_price_id          AS typePriceId,
//       f.is_cancel                AS feeIsCancel,
//       f.fee_number               AS feeNumber,
//       fc.cancel_no               AS cancelNo,
//       si.insurance_amount        AS insuranceAmount,
//       fdd.discount               AS discount,
//       hrs.is_pay_before          AS payBefore
//
//
//FROM hms.register_service hrs
//         JOIN hms.register hr ON hrs.register_id = hr.id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
//         JOIN hms.patient hp ON hrs.patient_id = hp.id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
//         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
//         LEFT JOIN system.sys_category sc ON hrs.type_price_id = sc.id
//         LEFT JOIN LATERAL (
//            SELECT f.*
//            FROM hms.fee f
//             JOIN hms.fee_detail fd ON fd.fee_id = f.id
//            WHERE fd.fee_item_id = hrs.id
//            LIMIT 1
//        ) f ON TRUE
//         LEFT JOIN hms.fee_cancel_detail fcd ON hrs.id = fcd.cancel_item
//         LEFT JOIN hms.fee_cancel fc ON fcd.cancel_id = fc.id
//         LEFT JOIN hms.service_insurance_detail si ON hrs.id = si.register_service_id
//         LEFT JOIN hms.fee_discount fdi ON hrs.register_id = fdi.register_id AND f.id = fdi.pay_id
//         LEFT JOIN hms.fee_discount_detail fdd ON fdi.id = fdd.discount_id AND hrs.id = fdd.discount_item
//WHERE hrs.register_id = CAST(:registerId AS uuid)
//  AND hrs.is_active = TRUE
//  AND hrs.is_deleted = FALSE
//  AND hrs.is_contract IS NOT TRUE
//  AND (
//  (:statusPayment = FALSE AND (hrs.fee_status IS NULL OR hrs.fee_status = cast(:#{#feeStatusUnPaid.name} as hms.fee_status)))
//  OR (:statusPayment = TRUE AND (hrs.fee_status IS NULL OR hrs.fee_status = cast(:#{#feeStatusUnPaid.name} as hms.fee_status)
//   OR hrs.fee_status = cast(:#{#feeStatusPaid.name} as hms.fee_status)))
//)
//    """,
//        nativeQuery = true
//    )
//    fun getLstRSForPayment(
//        registerId: UUID,
//        statusPayment: Boolean,
//        pageable: Pageable,
//        feeStatusUnPaid: FeeStatus = FeeStatus.UNPAID,
//        feeStatusPaid: FeeStatus = FeeStatus.PAID,
//    ): Page<RegisterServiceResponse>

@Query(
    """
    SELECT hrs.id                     AS serviceId,
       ss.name                    AS serviceName,
       sc.name                    AS priceType,
       hrs.is_combo               AS combo,
       hrs.price                  AS price,
       hrs.quantity               AS quantity,
       ((hrs.price + COALESCE(hrs.additional_fee, 0)) * hrs.quantity)   AS intoMoney,
       COALESCE(hrs.additional_fee, 0)   AS additionalFee,
       (hrs.price * hrs.quantity) AS costAfter,
       hrs.status                 AS status,
       hrs.fee_status             AS feeStatus,
       hr.id                      AS registerId,
       hp.id                      AS patientId,
       hr.code                    AS registerCode,
       hr.register_type           AS registerType,
       hrs.combo_id               AS comboId,
       hrs.service_id             AS sId,
       hrs.type_price_id          AS typePriceId,
       f.is_cancel                AS feeIsCancel,
       f.fee_number               AS feeNumber,
       fc.cancel_no               AS cancelNo,
       si.insurance_amount        AS insuranceAmount,
       fdd.discount               AS discount,
       hrs.is_pay_before          AS payBefore


FROM hms.register_service hrs
         JOIN hms.register hr ON hrs.register_id = hr.id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
         JOIN hms.patient hp ON hrs.patient_id = hp.id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
         LEFT JOIN system.sys_category sc ON hrs.type_price_id = sc.id
         LEFT JOIN LATERAL (
            SELECT f.*
            FROM hms.fee f
             JOIN hms.fee_detail fd ON fd.fee_id = f.id
            WHERE fd.fee_item_id = hrs.id
            LIMIT 1
        ) f ON TRUE
         LEFT JOIN hms.fee_cancel fc ON f.fee_number = fc.fee_cancel_no
         LEFT JOIN hms.service_insurance_detail si ON hrs.id = si.register_service_id
         LEFT JOIN hms.fee_discount fdi ON hrs.register_id = fdi.register_id AND f.id = fdi.pay_id
         LEFT JOIN hms.fee_discount_detail fdd ON fdi.id = fdd.discount_id AND hrs.id = fdd.discount_item
WHERE hrs.register_id = CAST(:registerId AS uuid)
  AND hrs.is_active = TRUE
  AND hrs.is_deleted = FALSE
  AND hrs.is_contract IS NOT TRUE
  AND (
  (:statusPayment = FALSE AND (hrs.fee_status IS NULL OR hrs.fee_status = cast(:#{#feeStatusUnPaid.name} as hms.fee_status)))
  OR (:statusPayment = TRUE AND (hrs.fee_status IS NULL OR hrs.fee_status = cast(:#{#feeStatusUnPaid.name} as hms.fee_status)
   OR hrs.fee_status = cast(:#{#feeStatusPaid.name} as hms.fee_status)))
)
    """,
    nativeQuery = true
)
fun getLstRSForPayment(
    registerId: UUID,
    statusPayment: Boolean,
    pageable: Pageable,
    feeStatusUnPaid: FeeStatus = FeeStatus.UNPAID,
    feeStatusPaid: FeeStatus = FeeStatus.PAID,
): Page<RegisterServiceResponse>

    @Query(
        """
SELECT hf.id          AS feeId,
       hf.fee_number AS feeNumber,
       hf.register_id AS registerId,
       hf.service_combo_customer_id AS serviceComboCustomerId,
       hf.fee_payment_total AS feePaymentTotal
FROM hms.fee hf
WHERE hf.is_deleted = FALSE
  AND hf.is_active = TRUE
  AND hf.is_cancel is NULL OR hf.is_cancel = FALSE
  AND (
        (:registerId IS NOT NULL AND hf.register_id = :registerId)
     OR (:serviceComboCustomerId IS NOT NULL AND hf.service_combo_customer_id = :serviceComboCustomerId)
  )
    """, nativeQuery = true
    )
    fun findAllByRegisterIdOrComboId(registerId: UUID?, serviceComboCustomerId: UUID?): List<FeeResponse>

    @Query(
        value = """
            SELECT t.customerCode,
       t.registerCode,
       t.customerName,
       t.yearOfBirth,
       t.transactionDate,
       t.transactionType,
       t.amount,
       t.profileCode,
       t.employeeName,
       t.source_table,
       t.siteId
FROM (
         -- fee
         SELECT hp.code             AS customerCode,
                hr.code             AS registerCode,
                hp.full_name        AS customerName,
                hp.year_of_birth    AS yearOfBirth,
                f.fee_payment_date          AS transactionDate,
                fee_type_map.name   AS transactionType,
                f.fee_payment_total AS amount,
                f.fee_number        AS profileCode,
                se.full_name        AS employeeName,
                'fee'               AS source_table,
                f.site_id           AS siteId
         FROM hms.fee f
                  LEFT JOIN hms.register hr ON f.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                  LEFT JOIN hms.patient hp ON f.pid = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON f.fee_emp = se.id
                  LEFT JOIN (VALUES ('T', 'Thu dịch vụ chỉ định'),
                                    ('A', 'Tạm ứng'),
                                    ('H', 'Hoàn trả'),
                                    ('G', 'Thu gói'),
                                    ('P', 'Thu thuốc')) AS fee_type_map(type, name)
                            ON f.fee_type::text = fee_type_map.type
         WHERE f.is_active = TRUE
           AND f.is_deleted = FALSE

         UNION ALL

         -- fee_advance
         SELECT hp.code,
                hr.code,
                hp.full_name,
                hp.year_of_birth,
                fa.fee_advance_time,
                'Tạm ứng',
                fa.fee_advance,
                fa.advance_no,
                se.full_name,
                'fee_advance',
                fa.site_id AS siteId
         FROM hms.fee_advance fa
                  LEFT JOIN hms.register hr ON fa.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                  LEFT JOIN hms.patient hp ON fa.patient_id = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
         WHERE fa.is_active = TRUE
           AND fa.is_deleted = FALSE

         UNION ALL

         -- fee_return
         SELECT hp.code,
                hr.code,
                hp.full_name,
                hp.year_of_birth,
                fr.fee_return_time,
                sc.name,
                fr.fee_return,
                fr.return_no,
                se.full_name,
                'fee_return',
                fr.site_id
         FROM hms.fee_return fr
                  LEFT JOIN hms.register hr ON fr.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                  LEFT JOIN hms.patient hp ON fr.patient_id = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
                  LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
         WHERE fr.is_active = TRUE
           AND fr.is_deleted = FALSE

         UNION ALL

         -- fee_expense
         SELECT CASE WHEN fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) THEN hp.code ELSE NULL END,
                NULL,
                CASE WHEN fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) THEN hp.full_name ELSE NULL END,
                CASE
                    WHEN fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) THEN hp.year_of_birth
                    ELSE NULL END,
                fe.date,
                fee_type_expense.name,
                fe.total,
                fe.code,
                se.full_name,
                'fee_expense',
                fe.site_id
         FROM hms.fee_expense fe
                  LEFT JOIN hms.patient hp
                            ON fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) AND
                               fe.received_id = hp.id AND
                               hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fe.employee = se.id
                  LEFT JOIN (VALUES ('PATIENT', 'Chi cho bệnh nhân'),
                                    ('INTERNAL', 'Chi nội bộ'),
                                    ('OTHER', 'Chi khác')) AS fee_type_expense(type, name)
                            ON fe.type::text = fee_type_expense.type
         WHERE fe.is_active = TRUE
           AND fe.is_deleted = FALSE

         UNION ALL

         -- fee_cash_other
         SELECT CASE WHEN fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) THEN hp.code ELSE NULL END,
                NULL,
                CASE
                    WHEN fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) THEN hp.full_name
                    ELSE NULL END,
                CASE
                    WHEN fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) THEN hp.year_of_birth
                    ELSE NULL END,
                fc.date,
                fee_cash_other_type.name,
                fc.total,
                fc.code,
                se.full_name,
                'fee_cash_other',
                fc.site_id
         FROM hms.fee_cash_other fc
                  LEFT JOIN hms.patient hp ON fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) AND
                                              fc.payer_id = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fc.employee = se.id
                  LEFT JOIN (VALUES ('PATIENT', 'Thu từ bệnh nhân'),
                                    ('INTERNAL', 'Thu từ nội bộ'),
                                    ('OTHER', 'Thu khác')) AS fee_cash_other_type(type, name)
                            ON fc.type::text = fee_cash_other_type.type
         WHERE fc.is_active = TRUE
           AND fc.is_deleted = FALSE) t
WHERE 1 = 1
            AND
                (coalesce(:#{#searchModel.customerCode}, null) is null or lower(t.customerCode) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.registerCode}, null) is null or lower(t.registerCode) like concat('%',lower(:#{#searchModel.registerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.customerName}, null) is null or lower(t.customerName) like concat('%',lower(:#{#searchModel.customerName}),'%'))
            AND
                (coalesce(:#{#searchModel.profileCode}, null) is null or lower(t.profileCode) like concat('%',lower(:#{#searchModel.profileCode}),'%'))
            AND
                (coalesce(:#{#searchModel.employeeName}, null) is null or lower(t.employeeName) like concat('%',lower(:#{#searchModel.employeeName}),'%'))
            AND (coalesce(:#{#siteId}, NULL) IS NULL OR siteId = :#{#siteId})
            AND (
            coalesce(:#{#searchModel.transactionFromDate}, null) IS NULL
            OR transactionDate >= TO_TIMESTAMP(:#{#searchModel.transactionFromDate}, 'YYYY-MM-DD')  
            )
            AND (
            coalesce(:#{#searchModel.transactionToDate}, null) IS NULL
            OR transactionDate < TO_TIMESTAMP(:#{#searchModel.transactionToDate}, 'YYYY-MM-DD') + interval '1 day'
            )
            AND (
            coalesce(:#{#searchModel.transactionType}, null) IS NULL
            OR lower(t.transactionType) LIKE concat('%', lower(:#{#searchModel.transactionType}), '%')
            )
        
        """,
        countQuery = """
            SELECT COUNT(1)
            FROM (
                -- fee
         SELECT hp.code             AS customerCode,
                hr.code             AS registerCode,
                hp.full_name        AS customerName,
                hp.year_of_birth    AS yearOfBirth,
                f.fee_payment_date          AS transactionDate,
                fee_type_map.name   AS transactionType,
                f.fee_payment_total AS amount,
                f.fee_number        AS profileCode,
                se.full_name        AS employeeName,
                'fee'               AS source_table,
                f.site_id           AS siteId
         FROM hms.fee f
                  LEFT JOIN hms.register hr ON f.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                  LEFT JOIN hms.patient hp ON f.pid = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON f.fee_emp = se.id
                  LEFT JOIN (VALUES ('T', 'Thu dịch vụ chỉ định'),
                                    ('A', 'Tạm ứng'),
                                    ('H', 'Hoàn trả'),
                                    ('G', 'Thu gói'),
                                    ('P', 'Thu thuốc')) AS fee_type_map(type, name)
                            ON f.fee_type::text = fee_type_map.type
         WHERE f.is_active = TRUE
           AND f.is_deleted = FALSE

         UNION ALL

         -- fee_advance
         SELECT hp.code,
                hr.code,
                hp.full_name,
                hp.year_of_birth,
                fa.fee_advance_time,
                'Tạm ứng',
                fa.fee_advance,
                fa.advance_no,
                se.full_name,
                'fee_advance',
                fa.site_id AS siteId
         FROM hms.fee_advance fa
                  LEFT JOIN hms.register hr ON fa.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                  LEFT JOIN hms.patient hp ON fa.patient_id = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
         WHERE fa.is_active = TRUE
           AND fa.is_deleted = FALSE

         UNION ALL

         -- fee_return
         SELECT hp.code,
                hr.code,
                hp.full_name,
                hp.year_of_birth,
                fr.fee_return_time,
                sc.name,
                fr.fee_return,
                fr.return_no,
                se.full_name,
                'fee_return',
                fr.site_id
         FROM hms.fee_return fr
                  LEFT JOIN hms.register hr ON fr.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                  LEFT JOIN hms.patient hp ON fr.patient_id = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
                  LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
         WHERE fr.is_active = TRUE
           AND fr.is_deleted = FALSE

         UNION ALL

         -- fee_expense
         SELECT CASE WHEN fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) THEN hp.code ELSE NULL END,
                NULL,
                CASE WHEN fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) THEN hp.full_name ELSE NULL END,
                CASE
                    WHEN fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) THEN hp.year_of_birth
                    ELSE NULL END,
                fe.date,
                fee_type_expense.name,
                fe.total,
                fe.code,
                se.full_name,
                'fee_expense',
                fe.site_id
         FROM hms.fee_expense fe
                  LEFT JOIN hms.patient hp
                            ON fe.type = cast(:#{#feeExpenseType.name} as hms.fee_type_expense) AND
                               fe.received_id = hp.id AND
                               hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fe.employee = se.id
                  LEFT JOIN (VALUES ('PATIENT', 'Chi cho bệnh nhân'),
                                    ('INTERNAL', 'Chi nội bộ'),
                                    ('OTHER', 'Chi khác')) AS fee_type_expense(type, name)
                            ON fe.type::text = fee_type_expense.type
         WHERE fe.is_active = TRUE
           AND fe.is_deleted = FALSE

         UNION ALL

         -- fee_cash_other
         SELECT CASE WHEN fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) THEN hp.code ELSE NULL END,
                NULL,
                CASE
                    WHEN fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) THEN hp.full_name
                    ELSE NULL END,
                CASE
                    WHEN fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) THEN hp.year_of_birth
                    ELSE NULL END,
                fc.date,
                fee_cash_other_type.name,
                fc.total,
                fc.code,
                se.full_name,
                'fee_cash_other',
                fc.site_id
         FROM hms.fee_cash_other fc
                  LEFT JOIN hms.patient hp ON fc.type = cast(:#{#feeCashOtherType.name} as hms.fee_cash_other_type) AND
                                              fc.payer_id = hp.id AND hp.is_deleted = FALSE
                  LEFT JOIN system.sys_employee se ON fc.employee = se.id
                  LEFT JOIN (VALUES ('PATIENT', 'Thu từ bệnh nhân'),
                                    ('INTERNAL', 'Thu từ nội bộ'),
                                    ('OTHER', 'Thu khác')) AS fee_cash_other_type(type, name)
                            ON fc.type::text = fee_cash_other_type.type
         WHERE fc.is_active = TRUE
           AND fc.is_deleted = FALSE
            ) t
            WHERE 1 = 1
                      AND
                (coalesce(:#{#searchModel.customerCode}, null) is null or lower(t.customerCode) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.registerCode}, null) is null or lower(t.registerCode) like concat('%',lower(:#{#searchModel.registerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.customerName}, null) is null or lower(t.customerName) like concat('%',lower(:#{#searchModel.customerName}),'%'))
            AND
                (coalesce(:#{#searchModel.profileCode}, null) is null or lower(t.profileCode) like concat('%',lower(:#{#searchModel.profileCode}),'%'))
            AND
                (coalesce(:#{#searchModel.employeeName}, null) is null or lower(t.employeeName) like concat('%',lower(:#{#searchModel.employeeName}),'%'))
                
            AND (coalesce(:#{#siteId}, NULL) IS NULL OR siteId = :#{#siteId})
            AND (
            coalesce(:#{#searchModel.transactionFromDate}, null) IS NULL
            OR transactionDate >= TO_TIMESTAMP(:#{#searchModel.transactionFromDate}, 'YYYY-MM-DD')  
            )
            AND (
            coalesce(:#{#searchModel.transactionToDate}, null) IS NULL
            OR transactionDate < TO_TIMESTAMP(:#{#searchModel.transactionToDate}, 'YYYY-MM-DD') + interval '1 day'
            )
            AND (
            coalesce(:#{#searchModel.transactionType}, null) IS NULL
            OR lower(t.transactionType) LIKE concat('%', lower(:#{#searchModel.transactionType}), '%')
            )
        """,
        nativeQuery = true
    )
    fun searchTransactionHistory(
        searchModel: TransactionHistorySearchModel?,
        siteId: UUID?,
        feeExpenseType: FeeTypeExpense?,
        feeCashOtherType: FeeCashOtherType?,
        pageable: Pageable,
    ): Page<FeeResponseSearchDataModel>

    override fun findById(id: UUID): Optional<Fee>

    @Query(
        value = """
        SELECT hf.id                AS feeId,
       hf.fee_number        AS feeNumber,
       hr.code              AS registerCode,
       hp.full_name         AS customerName,
       hp.year_of_birth     AS yearOfBirth,
       hp.date_of_birth     AS dateOfBirth,
       gender.name          AS gender,
       hf.fee_payment_total AS feePaymentTotal,
       hf.fee_date          AS feeDate,
       hf.fee_type          AS feeType,
       hf.fee_status        AS feeStatus,
       se.full_name        AS feeEmp,
       hf.register_id       AS registerId,
       hf.service_combo_customer_id AS serviceComboCustomerId,
       hf.isvat             AS vat

FROM hms.fee hf
         LEFT JOIN hms.register hr
                   ON hf.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
         LEFT JOIN hms.patient hp ON hf.pid = hp.id
         LEFT JOIN system.sys_category gender ON hp.gender = gender.id AND gender.is_deleted = FALSE AND gender.is_active = TRUE
         LEFT JOIN system.sys_employee se ON hf.fee_emp = se.id
WHERE hf.is_active = TRUE
  AND hf.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND hf.is_cancel = FALSE
    AND (coalesce(:#{#searchModel.vnInsNum}, null) is null or
       lower(hr.vn_ins_num) like concat('%', lower(:#{#searchModel.vnInsNum}), '%'))
  AND (coalesce(:#{#searchModel.gender}, null) IS NULL OR hp.gender = :#{#searchModel.gender})
  AND (coalesce(:#{#searchModel.registerCode}, null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
  AND (coalesce(:#{#searchModel.customerName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.customerName}), '%'))
  AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR hr.request_type = :#{#searchModel.requestType})
  AND (coalesce(:#{#searchModel.feeEmp}, null) IS NULL OR hf.fee_emp = :#{#searchModel.feeEmp})
    AND
    (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= :#{#searchModel.fromDateOfBirth})
    AND
    (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= :#{#searchModel.toDateOfBirth})
    AND
    (coalesce(:#{#searchModel.paymentFromDate}, null) IS NULL OR hf.fee_date >= :#{#searchModel.paymentFromDate})
    AND
    (coalesce(:#{#searchModel.paymentToDate}, null) IS NULL OR hf.fee_date <= :#{#searchModel.paymentToDate})
ORDER BY hf.fee_time DESC
    """,
        nativeQuery = true
    )
    fun searchFeeComplete(
        searchModel: RegisterCompletePaymentSearchModel?,
        pageable: Pageable,
        feeType: FeeType? = FeeType.T,
    ): Page<RegisterCompletePaymentSearchDataModel>

    @Query(
        """
    SELECT DISTINCT scc.id             AS serviceId,
                sc.name            AS serviceName,
                ''                 AS priceType,
                TRUE               AS combo,
                scc.price_sell     AS price,
                1                  AS quantity,
                scc.price_sell * 1 AS intoMoney,
                0                  AS discount,
                scc.price_sell * 1 AS costAfter,
                NULL               AS status,
                scc.payment_status AS feeStatus,
                NULL               AS registerId,
                hp.id              AS patientId,
                NULL               AS registerCode,
                NULL               AS registerType,
                NULL               AS feeAdvance,
                scc.combo_id       AS comboId,
                f.is_cancel        AS feeIsCancel,
                f.fee_number       AS feeNumber,
                fc.cancel_no       AS cancelNo
FROM hms.service_combo_customer scc
         LEFT JOIN hms.patient hp ON scc.customer_id = hp.id
         LEFT JOIN system.sys_service_combo sc ON scc.combo_id = sc.id
         LEFT JOIN hms.fee f ON f.service_combo_customer_id = scc.id
         LEFT JOIN hms.fee_cancel fc ON f.id = fc.fee_cancel_ref
WHERE scc.id = :serviceComboCustomerId
  AND hp.is_deleted = FALSE
  AND hp.is_active = TRUE
  AND scc.is_active = TRUE
  AND scc.is_deleted = FALSE
  AND (coalesce(:#{#paymentStatus}, null) is null or scc.payment_status = cast(:#{#paymentStatus?.name} as hms.customer_payment_status ))
  AND scc.active_time <= CURRENT_TIMESTAMP
  AND CURRENT_TIMESTAMP < scc.expire_time
    """, nativeQuery = true
    )
    fun getServiceComBoCustomer(
        serviceComboCustomerId: UUID,
        paymentStatus: FeeStatus?,
        pageable: Pageable,
    ): Page<RegisterServiceResponse>

    @Query(
        """
                SELECT 
                 hr.id              AS id,
                 hr.site_id         AS siteId,
                 hr.code            AS code,
                 hr.patient_id      AS patientId,
                 hr.register_type   AS registerType,
                 hr.request_type    AS requestType
                 FROM hms.register hr
                WHERE hr.id = :registerId
                        AND hr.is_deleted = FALSE
                        AND hr.is_active = TRUE
    """, nativeQuery = true
    )
    fun findRegisterById(registerId: UUID?): RegisterResponse

    @Query(
        """
        with feeDetailMain as (
            select 
                f.fee_type::text as feeType, -- QC-CRUD #5: cast de UNION khop kieu voi fee_pharma.fee_type (varchar)
                f.fee_number as feeNumber,
                f.fee_payment_date as feePaymentDate,
                f.fee_payment_time::time as feePaymentTime,
                f.fee_payment_total as feePayment,
                f.vat_number as vatNumber,
                s.name as siteName,
                e.full_name as empOrderName,
                fd.fee_item_id as feeItemId,
                case when f.service_combo_customer_id is null then 'DV'
                    when f.service_combo_customer_id is not null then 'COMBO'
                end as loaiDichVu
            from hms.fee_detail fd 
            join hms.fee f on fd.fee_id = f.id and f.pid = :patientId
            left join system.sys_site s on fd.site_id =s.id
            left join system.sys_employee e on fd.emp_order_id = e.id 
        where fd.is_active = true and fd.is_deleted = false
        and f.is_cancel = false 
        ),
        feeServices as (
            select 
                m.*,
                coalesce(sc.name, ss.name) AS feeItemName
            from feeDetailMain m
            left join hms.service_combo_customer scc on m.feeItemId = scc.id and m.loaiDichVu = 'COMBO'
            left join system.sys_service_combo sc on scc.combo_id = sc.id
            left join hms.register_service rs on m.feeItemId = rs.id and m.loaiDichVu = 'DV'
            left join system.sys_service ss on rs.service_id = ss.id
        ),
        feePharma AS (
            SELECT 
                fp.fee_type::text AS feeType,
                fp.fee_number AS feeNumber,
                fp.fee_payment_date AS feePaymentDate,
                fp.fee_payment_time AS feePaymentTime,
                fp.fee_payment_total AS feePayment,
                fp.vat_number AS vatNumber,
                s.name AS siteName,
                e.full_name AS empOrderName,
                NULL::uuid AS feeItemId,
                NULL::text AS loaiDichVu,
                'Đơn thuốc' AS feeItemName
            from hms.fee_pharma fp
            join hms.fee_pharma_stock_doc fpsd on fp.id = fpsd.fee_id
            join hms.pharma_stock_document psd on psd.id = fpsd.stock_doc_id
            left join system.sys_site s on s.id = psd.site_id
            left join system.sys_employee e on e.id = fp.fee_emp
            where fp.pid = :patientId
                and psd.is_deleted = false 
                and psd.is_active = true
        )
            
        select * from feeServices
        union all 
        select * from feePharma;
    """,
        countQuery = """
        select  count(1)
        from hms.fee_detail fd 
            join hms.fee f on fd.fee_id = f.id and f.pid = :patientId
        where fd.is_active = true and fd.is_deleted = false
        """,
        nativeQuery = true
    )
    fun getAllPaymentByPatientId(patientId: UUID, pageable: Pageable): Page<PaymentDetailHistoriesProject>

    @Query(
        """
        SELECT f.fee_number                                                  AS feeNumber,
       f.id                                                          AS feeId,
       hp.code                                                       AS patientCode,
       hr.code                                                       AS registerCode,
       hp.full_name                                                  AS customerName,
       CASE
           WHEN hp.gender = 1 THEN 'Nam'
           ELSE 'Nữ' END                                             AS gender,
       ((SELECT EXTRACT(YEAR FROM CURRENT_DATE)) - hp.year_of_birth) AS age,
       hp.full_address                                               AS fullAddress,
       ss.name                                                       AS siteName,
       ss.full_add                                                   AS siteAddress,
       ss.phone_number                                               AS sitePhone,
       ss.email                                                      AS siteEmail,
       ss.fax_number                                                 AS siteFax,
       f.fee_payment_total                                           AS feePaymentTotal,
       f.fee_payment                                                 AS feePayment,
       f.patient_pay                                                 AS patientPay,
       f.patient_leftover                                            AS patientLeftover
FROM hms.fee f
         LEFT JOIN hms.patient hp ON f.pid = hp.id
         LEFT JOIN hms.register hr ON f.register_id = hr.id
         LEFT JOIN system.sys_site ss ON f.site_id = ss.id
WHERE f.pid = :patientId
  AND f.site_id = :siteId
  AND f.register_id = :registerId
    """, nativeQuery = true
    )
    fun getDataPaymentGeneralExport(
        patientId: UUID,
        registerId: UUID?,
        siteId: UUID?,
    ): PaymentGeneralExportDataInterface

    @Query(
        """
        SELECT hrs.id               AS registerServiceId,
       hrs.service_group_id AS serviceGroupId,
       sg.name              AS serviceGroupName,
       ss.name              AS serviceName,
       hrs.price            AS price,
       hrs.quantity         AS quantity,
       hrs.price * hrs.quantity AS intoMoney
FROM hms.register_service hrs
         LEFT JOIN system.sys_service_group sg ON hrs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
WHERE hrs.fee_id = :feeId AND hrs.register_id = :registerId
    """, nativeQuery = true
    )
    fun getServiceInRegister(feeId: UUID?, registerId: UUID?): List<FeeDetailExportResInterface>

    @Query(
        """
        SELECT scd.id                         AS registerServiceId,
            ss.service_group_id            AS serviceGroupId,
            sg.name                        AS serviceGroupName,
            ss.name                        AS serviceName,
            spd.price_combo                AS price,
            scd.quantity                   AS quantity,
            spd.price_combo * scd.quantity AS intoMoney
        FROM hms.service_combo_customer_detail scd
        LEFT JOIN hms.service_combo_customer scc ON scd.service_combo_customer_id = scc.id
        INNER JOIN system.sys_service_combo_detail spd
                    ON scd.service_id = spd.service_id AND scc.combo_id = spd.combo_id
        LEFT JOIN system.sys_service ss ON scd.service_id = ss.id
        LEFT JOIN system.sys_service_group sg ON ss.service_group_id = sg.id
        WHERE scc.id = :serviceComboCustomerId
    """, nativeQuery = true
    )
    fun getServiceInServiceComboCustomer(serviceComboCustomerId: UUID?): List<FeeDetailExportResInterface>

    @Query(
        """
        SELECT scc.id           AS registerServiceId,
       null             AS serviceGroupId,
       'Thanh toán gói' AS serviceGroupName,
       sc.name          AS serviceName,
       scc.price_sell   AS price,
       1                AS quantity,
       scc.price_sell   AS intoMoney
FROM hms.service_combo_customer scc
         LEFT JOIN system.sys_service_combo sc ON scc.combo_id = sc.id
WHERE scc.id = :serviceComboCustomerId
    """, nativeQuery = true
    )
    fun getInForServiceComboCustomerForExport(serviceComboCustomerId: UUID?): List<FeeDetailExportResInterface>

    @Query(
        """
       SELECT f.fee_number                                                  AS feeNumber,
       f.id                                                          AS feeId,
       hp.code                                                       AS patientCode,
       hr.code                                                       AS registerCode,
       hp.full_name                                                  AS customerName,
       gender.name                                                   as gender,
       ((SELECT EXTRACT(YEAR FROM CURRENT_DATE)) - hp.year_of_birth) AS age,
       hp.full_address                                               AS fullAddress,
       ss.name                                                       AS siteName,
       ss.full_add                                                   AS siteAddress,
       ss.phone_number                                               AS sitePhone,
       ss.email                                                      AS siteEmail,
       ss.fax_number                                                 AS siteFax,
       f.fee_payment_total                                           AS feePaymentTotal,
       f.fee_payment                                                 AS feePayment,
       f.patient_pay                                                 AS patientPay,
       f.patient_leftover                                            AS patientLeftover,
       f.fee_date                                                    AS feeDate
FROM hms.fee f
         LEFT JOIN hms.patient hp ON f.pid = hp.id
         LEFT JOIN hms.register hr ON f.register_id = hr.id
         LEFT JOIN system.sys_site ss ON f.site_id = ss.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id and gender.is_active = TRUE AND gender.is_deleted = FALSE
WHERE f.id = :feeId
    """, nativeQuery = true
    )
    fun getDataExportTransactionHistory(
        feeId: UUID?,
    ): PaymentGeneralExportDataInterface

    @Query(
        """
    SELECT f.*
    FROM hms.fee_cancel fc
             INNER JOIN hms.fee f ON fc.fee_cancel_ref = f.id
             INNER JOIN hms.fee_return fr ON fc.id = fr.fee_return_ref
    WHERE fr.id = :feeReturnId
    """,
        nativeQuery = true
    )
    fun findFeeByFeeReturnId(feeReturnId: UUID?): Fee?

    @Query(
        """
    SELECT f.id AS feeId,
    f.fee_number AS feeNumber,
    f.fee_payment_total AS feePaymentTotal,
    f.fee_discount AS feeDiscount,
    r.code AS registerCode,
    p.full_name AS patientName
FROM hms.fee f
LEFT JOIN hms.register r ON f.register_id = r.id
LEFT JOIN hms.patient p ON f.pid = p.id
WHERE f.is_active = TRUE
  AND f.is_deleted = false
  AND (f.fee_status is null or f.fee_status = 0)
  AND f.site_id = :siteId
    """, nativeQuery = true
    )
    fun getAllFeeCompleteByFeeStatus(feeStatus: Number, siteId: UUID?): List<FeeResponse>

    @Query(
        """
    SELECT f.id AS feeId,
    f.fee_number AS feeNumber,
    f.fee_payment_total AS feePaymentTotal,
    f.fee_discount AS feeDiscount,
    r.code AS registerCode,
    p.full_name AS patientName
FROM hms.fee f
LEFT JOIN hms.register r ON f.register_id = r.id
LEFT JOIN hms.patient p ON f.pid = p.id
WHERE f.is_active = TRUE
  AND f.is_deleted = false
  AND (f.fee_status is null or f.fee_status = :feeStatus)
  AND f.fee_date = :feeDate
  AND f.site_id = :siteId
    """, nativeQuery = true
    )
    fun getAllFeeCompleteByFeeStatusAndFeeDate(feeStatus: Int?, feeDate: LocalDate?, siteId: UUID?): List<FeeResponse>

    @Query(
        """
    SELECT f.id           AS feeId,
       f.fee_number   AS feeNumber,
       p.full_name    AS buyerName,
       p.email        AS buyerEmail,
       p.phone_number AS buyerPhone,
       p.id_num       AS buyerCitizenIdNumber
FROM hms.fee f
         LEFT JOIN hms.patient p ON f.pid = p.id
WHERE f.is_deleted = FALSE
  AND f.is_active = TRUE
  AND p.is_deleted = FALSE
  AND f.id = :feeId
    """,
        nativeQuery = true
    )
    fun getInfoBuyerByFeeId(feeId: UUID?): BuyerResponse?

    fun findAllByIdIn(ids: MutableCollection<UUID>): MutableList<Fee>

    @Query(
        """
    SELECT hrs.id                     AS serviceId,
       ss.name                    AS serviceName,
       sc.name                    AS priceType,
       hrs.is_combo               AS combo,
       hrs.price                  AS price,
       hrs.quantity               AS quantity,
       ((hrs.price + COALESCE(hrs.additional_fee, 0)) * hrs.quantity - coalesce(fdd.discount,0))   AS intoMoney,
       COALESCE(hrs.additional_fee, 0)   AS additionalFee,
       (hrs.price * hrs.quantity) AS costAfter,
       hrs.status                 AS status,
       hrs.fee_status             AS feeStatus,
       hr.id                      AS registerId,
       hp.id                      AS patientId,
       hr.code                    AS registerCode,
       hr.register_type           AS registerType,
       hrs.combo_id               AS comboId,
       hrs.service_id             AS sId,
       hrs.type_price_id          AS typePriceId,
       f.is_cancel                AS feeIsCancel,
       f.fee_number               AS feeNumber,
       f.id                       as feeId,
       fc.cancel_no               AS cancelNo,
       si.insurance_amount        AS insuranceAmount,
       fdd.discount               AS discount,
       f.fee_date               AS feeDate


FROM hms.register_service hrs
         JOIN hms.register hr ON hrs.register_id = hr.id
         JOIN hms.patient hp ON hrs.patient_id = hp.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
         LEFT JOIN system.sys_category sc ON hrs.type_price_id = sc.id
         LEFT JOIN hms.fee_detail fd ON hrs.id = fd.fee_item_id
         LEFT JOIN hms.fee f ON fd.fee_id = f.id
         LEFT JOIN hms.fee_cancel_detail fcd ON hrs.id = fcd.cancel_item
         LEFT JOIN hms.fee_cancel fc ON fcd.cancel_id = fc.id
         LEFT JOIN hms.service_insurance_detail si ON hrs.id = si.register_service_id
         LEFT JOIN hms.fee_discount fdi ON hrs.register_id = fdi.register_id AND f.id = fdi.pay_id
         LEFT JOIN hms.fee_discount_detail fdd ON fdi.id = fdd.discount_id AND hrs.id = fdd.discount_item
WHERE hrs.register_id = :#{#searchModel.registerId}
  AND hp.is_deleted = FALSE
  AND hp.is_active = TRUE
  AND hrs.is_active = TRUE
  AND hrs.is_deleted = FALSE
  AND hr.is_deleted = FALSE
  AND hr.is_active = TRUE
  AND hr.id = :#{#searchModel.registerId}
  AND (coalesce(:#{#searchModel.keyword},null) is null or unaccent(f.fee_number) ilike concat('%',unaccent(:#{#searchModel.keyword}),'%'))
  
    """,
        nativeQuery = true
    )
    fun getMedicalHistoryFee(
        searchModel: SearchMedicalHistoryFeeRequest,
        pageable: Pageable,
    ): Page<RegisterServiceResponse>

    @Query(
        """
SELECT hf.id          AS feeId,
       hf.fee_number AS feeNumber,
       hf.register_id AS registerId,
       hf.service_combo_customer_id AS serviceComboCustomerId,
       hf.fee_payment_total AS feePaymentTotal
FROM hms.fee hf
INNER JOIN hms.register_service rs ON hf.id = rs.fee_id
WHERE hf.is_deleted = FALSE
  AND hf.is_active = TRUE
  AND hf.is_cancel is NULL OR hf.is_cancel = FALSE
  AND ( :registerServiceId IS NOT NULL AND rs.id = :registerServiceId )
    """, nativeQuery = true
    )
    fun findByRegisterServiceId(registerServiceId: UUID?): List<FeeResponse>
}