package vn.vietlife.reportservice.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeCashOtherType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.payment.FeeTypeExpense
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.payment.dto.*
import vn.vietlife.reportservice.payment.dto.request.SearchPaymentDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchReceiptDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchServiceRevenueDetailsRequest
import vn.vietlife.reportservice.payment.dto.request.SearchUnearnedRevenueRequest
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Repository
interface PaymentRepository : JpaRepository<PrintReportEntity, UUID> {

    @Query(
        """
       SELECT fd.id                                                         AS discountId,
       fd.discount_no                                                AS discountNo,
       hp.code                                                       AS customerCode,
       hr.code                                                       AS registerCode,
       hp.full_name                                                  AS customerName,
       gender.name                                                   as gender,
       ((SELECT EXTRACT(YEAR FROM CURRENT_DATE)) - hp.year_of_birth) AS age,
       hp.full_address                                               AS fullAddress,
       fd.discount_total                                             AS discountTotal,
       sc.name                                                       AS discountReason,
       ss.name                                                       AS siteName,
       ss.full_add                                                   AS siteAddress,
       ss.phone_number                                               AS sitePhone,
       ss.email                                                      AS siteEmail,
       ss.fax_number                                                 AS siteFax,
       fd.fee_discount_time                                          AS feeDiscountTime,
       se.full_name                                                  AS createdBy
FROM hms.fee_discount fd
         LEFT JOIN hms.patient hp ON fd.patient_id = hp.id
         LEFT JOIN hms.register hr ON fd.register_id = hr.id
         LEFT JOIN system.sys_site ss ON fd.site_id = ss.id
         LEFT JOIN system.sys_category sc ON fd.discount_reason = sc.id
         LEFT JOIN system.sys_employee se ON fd.employee_id = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id and gender.is_active = TRUE AND gender.is_deleted = FALSE
WHERE fd.id = :#{#discountId}
    """, nativeQuery = true
    )
    fun getDataPrintDiscount(discountId: UUID?): DiscountPrintRes

    @Query(
        """
       SELECT fa.id                                                         AS feeAdvanceId,
       fa.advance_no                                                 AS advanceNo,
       hp.code                                                       AS customerCode,
       CASE
           WHEN fa.register_id IS NOT NULL THEN hr.code
           WHEN fa.service_combo_customer_id IS NOT NULL THEN scc.contract_number
       END                                                           AS registerCode,
       hp.full_name                                                  AS customerName,
       gender.name                                                   AS gender,
       (EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth)          AS age,
       hp.full_address                                               AS fullAddress,
       fa.fee_advance                                                AS feeAdvance,
       sc.name                                                       AS feeAdvanceReason,
       fa.fee_advance_time                                           AS feeAdvanceTime,
       ss.name                                                       AS siteName,
       ss.full_add                                                   AS siteAddress,
       ss.phone_number                                               AS sitePhone,
       ss.email                                                      AS siteEmail,
       ss.fax_number                                                 AS siteFax,
       se.full_name                                                  AS createdBy
FROM hms.fee_advance fa
         LEFT JOIN hms.patient hp ON fa.patient_id = hp.id
         LEFT JOIN hms.register hr ON fa.register_id = hr.id
         LEFT JOIN hms.service_combo_customer scc ON fa.service_combo_customer_id = scc.id
         LEFT JOIN system.sys_site ss ON fa.site_id = ss.id
         LEFT JOIN system.sys_category sc ON fa.fee_advance_reason = sc.id
         LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                  AND gender.is_active = TRUE
                  AND gender.is_deleted = FALSE
WHERE fa.id = :#{#feeAdvanceId}
    """, nativeQuery = true
    )
    fun getDataPrintFeeAdvance(feeAdvanceId: UUID?): FeeAdvancePrintRes

    @Query(
        """
       SELECT f.fee_number                                                  AS feeNumber,
       f.id                                                          AS feeId,
       hp.code                                                       AS customerCode,
       hr.code                                                       AS registerCode,
       hp.full_name                                                  AS customerName,
       gender.name                                                   as gender,
       Case 
            WHEN hr.age is not null THEN hr.age
            WHEN hp.year_of_birth is not null THEN
       ((SELECT EXTRACT(YEAR FROM CURRENT_DATE)) - hp.year_of_birth) END AS age,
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
       f.fee_date                                                    AS feeDate,
       f.fee_discount                                                AS feeDiscount
FROM hms.fee f
         LEFT JOIN hms.patient hp ON f.pid = hp.id
         LEFT JOIN hms.register hr ON f.register_id = hr.id
         LEFT JOIN system.sys_site ss ON f.site_id = ss.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id and gender.is_active = TRUE AND gender.is_deleted = FALSE
WHERE f.id = :feeId
    """, nativeQuery = true
    )
    fun getDataPrintFee(
        feeId: UUID?
    ): FeePrintRes

    @Query(
        """
       SELECT hrs.id               AS registerServiceId,
       hrs.service_group_id AS serviceGroupId,
       sg.name              AS serviceGroupName,
       ss.name              AS serviceName,
       hrs.price            AS price,
       hrs.quantity         AS quantity,
       fd.fee_total_revenue AS intoMoney
FROM hms.fee_detail fd
         LEFT JOIN hms.register_service hrs ON fd.fee_item_id = hrs.id
         LEFT JOIN system.sys_service_group sg ON hrs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
WHERE fd.fee_id = :feeId
  AND hrs.register_id = :registerId
    """, nativeQuery = true
    )
    fun getLstFeeDetailByRegisterId(feeId: UUID?, registerId: UUID?): List<FeeDetailPrintRes>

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
         LEFT JOIN hms.fee f ON scc.id = f.service_combo_customer_id
WHERE scc.id = :serviceComboCustomerId
    """, nativeQuery = true
    )
    fun getFeeDetailByServiceComboCustomerId(serviceComboCustomerId: UUID?): List<FeeDetailPrintRes>

    @Query(
        """
       SELECT fr.id                                                AS feeReturnId,
       fr.return_no                                         AS returnNo,
       hp.code                                              AS customerCode,
       CASE
           WHEN fr.register_id IS NOT NULL THEN hr.code
           WHEN fr.service_combo_customer_id IS NOT NULL THEN scc.contract_number
           END                                              AS registerCode,
       hp.full_name                                         AS customerName,
       gender.name                                          AS gender,
       (EXTRACT(YEAR FROM CURRENT_DATE) - hp.year_of_birth) AS age,
       hp.full_address                                      AS fullAddress,
       fr.fee_return                                        AS feeReturn,
       sc.name                                              AS feeReturnReason,
       fr.fee_return_time                                   AS feeReturnTime,
       ss.name                                              AS siteName,
       ss.full_add                                          AS siteAddress,
       ss.phone_number                                      AS sitePhone,
       ss.email                                             AS siteEmail,
       ss.fax_number                                        AS siteFax,
       se.full_name                                         AS createdBy
FROM hms.fee_return fr
         LEFT JOIN hms.patient hp ON fr.patient_id = hp.id
         LEFT JOIN hms.register hr ON fr.register_id = hr.id
         LEFT JOIN hms.service_combo_customer scc ON fr.service_combo_customer_id = scc.id
         LEFT JOIN system.sys_site ss ON fr.site_id = ss.id
         LEFT JOIN system.sys_category sc ON fr.fee_return_reason = sc.id
         LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
WHERE fr.id = :#{#feeReturnId}
    """, nativeQuery = true
    )
    fun getDataPrintFeeReturn(feeReturnId: UUID?): FeeReturnPrintRes

    @Query(
        """
       SELECT fco.id                                            AS feeCashOtherId,
       TO_CHAR(fco.date, 'DD/MM/YYYY')                   AS date,
       fco.payer_name                                    AS payerName,
       fco.code                                          AS code,
       CASE 
            WHEN fco.type = CAST(:patientFeeCashOtherType AS hms.fee_cash_other_type) THEN p.full_address
            WHEN fco.type = CAST(:internalFeeCashOtherType AS hms.fee_cash_other_type) THEN d.name
            ELSE '' END AS fullAddress,
       fco.total                                         AS total,
       sc.name                                           AS reason,
       ss.name                                           AS siteName,
       ss.full_add                                       AS siteAddress,
       ss.phone_number                                   AS sitePhone,
       ss.email                                          AS siteEmail,
       ss.fax_number                                     AS siteFax
FROM hms.fee_cash_other fco
         LEFT JOIN hms.patient p ON fco.payer_id = p.id AND fco.type = CAST(:patientFeeCashOtherType AS hms.fee_cash_other_type)
         LEFT JOIN system.sys_employee se ON fco.payer_id = se.id AND fco.type = CAST(:internalFeeCashOtherType AS hms.fee_cash_other_type)
         LEFT JOIN system.sys_department d ON se.department_id = d.id AND d.is_deleted = FALSE AND d.is_active = TRUE
         LEFT JOIN system.sys_category sc ON fco.reason_id = sc.id
         LEFT JOIN system.sys_site ss ON fco.site_id = ss.id

WHERE fco.id = :#{#feeCashOtherId}
    """, nativeQuery = true
    )
    fun getDataPrintFeeCashOther(
        feeCashOtherId: UUID?,
        patientFeeCashOtherType: String = FeeCashOtherType.PATIENT.name,
        internalFeeCashOtherType: String = FeeCashOtherType.INTERNAL.name
    ): FeeCashOtherPrintRes

    @Query(
        """
       SELECT fe.id                                               AS feeExpenseId,
       TO_CHAR(fe.date, 'DD/MM/YYYY')                      AS date,
       fe.received_name                                    AS receivedName,
       fe.code                                             AS code,
       CASE 
            WHEN fe.type = CAST(:patientFeeTypeExpense AS hms.fee_type_expense) THEN p.full_address
            WHEN fe.type = CAST(:internalFeeTypeExpense AS hms.fee_type_expense) THEN d.name
            ELSE '' END AS fullAddress,
       fe.total                                            AS total,
       sc.name                                             AS reason,
       ss.name                                             AS siteName,
       ss.full_add                                         AS siteAddress,
       ss.phone_number                                     AS sitePhone,
       ss.email                                            AS siteEmail,
       ss.fax_number                                       AS siteFax
FROM hms.fee_expense fe
         LEFT JOIN hms.patient p ON fe.received_id = p.id AND fe.type = CAST(:patientFeeTypeExpense AS hms.fee_type_expense)
         LEFT JOIN system.sys_employee se ON fe.received_id = se.id AND fe.type = CAST(:internalFeeTypeExpense AS hms.fee_type_expense)
         LEFT JOIN system.sys_department d ON se.department_id = d.id AND d.is_deleted = FALSE AND d.is_active = TRUE
         LEFT JOIN system.sys_category sc ON fe.reason_id = sc.id
         LEFT JOIN system.sys_site ss ON fe.site_id = ss.id

WHERE fe.id = :#{#feeExpenseId}
    """, nativeQuery = true
    )
    fun getDataPrintFeeExpense(
        feeExpenseId: UUID,
        patientFeeTypeExpense: String = FeeTypeExpense.PATIENT.name,
        internalFeeTypeExpense: String = FeeTypeExpense.INTERNAL.name
    ): FeeExpensePrintRes

    @Query(
        """
       SELECT hp.code                                 AS customerCode,
       hr.code                                 AS registerCode,
       hp.full_name                            AS customerName,
       gender.name                             AS gender,
       hr.age                                  AS age,
       hp.phone_number                         AS phoneNumber,
       hp.full_address                         AS fullAddress,
       TO_CHAR(hp.date_of_birth, 'DD/MM/YYYY') AS dateOfBirth,
       TO_CHAR(hr.register_date, 'DD/MM/YYYY') AS registerDate,
       ss.name                                 AS siteName,
       ss.full_add                             AS siteAddress,
       ss.phone_number                         AS sitePhone,
       ss.email                                AS siteEmail,
       ss.fax_number                           AS siteFax,
       SUM(f.fee_payment_total)                AS feePaymentTotal,
       SUM(f.fee_payment)                      AS feePayment,
       SUM(f.patient_pay)                      AS patientPay,
       SUM(f.patient_leftover)                 AS patientLeftover,
       SUM(f.fee_discount)                     AS feeDiscount,
       eov.preliminary_diagnosis               AS preliminaryDiagnosis,
       ec.treatment_conclusion                 AS treatmentConclusion
FROM hms.register hr
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id
         LEFT JOIN system.sys_site ss ON hr.site_id = ss.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
         LEFT JOIN hms.fee f ON f.register_id = hr.id
         LEFT JOIN hms.exam e ON hr.id = e.register_id AND e.exam_doc_type = cast(:#{#examDocType.name} as hms.examination_doc_type )
         LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
         LEFT JOIN hms.exam_overview eov ON e.id = eov.exam_id
WHERE hr.id = :registerId
GROUP BY hp.code, hr.code, hp.full_name, gender.name, hr.age, hp.phone_number,
         hp.full_address,hp.date_of_birth, hr.register_date, ss.name, ss.full_add, ss.phone_number, ss.email, ss.fax_number,
         eov.preliminary_diagnosis, ec.treatment_conclusion
    """, nativeQuery = true
    )
    fun getDataGeneralRegister(registerId: UUID?, examDocType: ExaminationDocType = ExaminationDocType.PRIMARY ): FeePrintRes

    @Query(
        """
       SELECT hrs.id               AS registerServiceId,
       hrs.service_group_id AS serviceGroupId,
       sg.name              AS serviceGroupName,
       ss.name              AS serviceName,
       fd.fee_price_base    AS priceBase,
       fd.quantity          AS quantity,
       fd.fee_total_revenue AS feeTotalRevenue
FROM hms.fee_detail fd
         LEFT JOIN hms.register_service hrs ON fd.fee_item_id = hrs.id
         LEFT JOIN system.sys_service_group sg ON hrs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
WHERE hrs.register_id = :registerId
  AND hrs.is_cancel IS NOT TRUE
  AND hrs.is_active = TRUE
  AND hrs.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun getFeeDetailsByRegisterId(registerId: UUID?): List<FeeDetailRes>

    @Query(
        """
    SELECT siteId,
       date,
       SUM(totalRevenue) AS totalRevenue,
       SUM(totalExpense) AS totalExpense
FROM (
         -- Tổng thu từ bảng fee
         SELECT site_id                            AS siteId,
                TO_CHAR(DATE(fee_time), 'DD/MM/YYYY')                     AS date,
                SUM(fee_ins_payment + fee_payment) AS totalRevenue,
                0                                  AS totalExpense
         FROM hms.fee
         WHERE fee_time BETWEEN :#{#fromDate} AND :#{#toDate}
         GROUP BY site_id, DATE(fee_time)

         UNION ALL

         -- Tổng thu từ bảng fee_cash_other
         SELECT site_id    AS siteId,
                TO_CHAR(DATE(date), 'DD/MM/YYYY') AS date,
                SUM(total) AS totalRevenue,
                0          AS totalExpense
         FROM hms.fee_cash_other
         WHERE date BETWEEN :#{#fromDate} AND :#{#toDate}
         GROUP BY site_id, DATE(date)

         UNION ALL

         -- Tổng chi từ bảng fee_return
         SELECT fr.site_id            AS siteId,
                TO_CHAR(DATE(fee_return_time), 'DD/MM/YYYY') AS date,
                0                     AS totalRevenue,
                SUM(fr.fee_return)    AS totalExpense
         FROM hms.fee_return fr
                  LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
         WHERE fee_return_time BETWEEN :#{#fromDate} AND :#{#toDate}
         GROUP BY fr.site_id, DATE(fee_return_time)

         UNION ALL

         -- Tổng chi từ bảng fee_expense
         SELECT site_id    AS siteId,
                TO_CHAR(DATE(date), 'DD/MM/YYYY') AS date,
                0          AS totalRevenue,
                SUM(total) AS totalExpense
         FROM hms.fee_expense
         WHERE date BETWEEN :#{#fromDate} AND :#{#toDate}
         GROUP BY site_id, DATE(date)
     ) t
WHERE siteId = :#{#siteId}
GROUP BY siteId, date
ORDER BY TO_DATE(date, 'DD/MM/YYYY')
    """,
        nativeQuery = true
    )
    fun getDataBC01TongHopThuChi(
        siteId: UUID?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): List<BC01TongHopThuChiRes>

    @Query(
        """
    SELECT
    f.site_id AS siteId,
    TO_CHAR(f.fee_date, 'DD/MM/YYYY') AS feeDate,
    SUM(f.fee_payment_total) AS feePaymentTotal,
    SUM(f.fee_discount) AS feeDiscount,
    SUM(f.fee_payment) AS feePayment,
    (SELECT SUM(f1.fee_payment)
     FROM hms.fee f1
     LEFT JOIN system.sys_category sc1 ON f1.fee_payment_method_id = sc1.id
     WHERE sc1.code = '01'
       AND f1.site_id = f.site_id
       AND f1.fee_date = f.fee_date) AS cashAmount,
    (SELECT SUM(f2.fee_payment)
     FROM hms.fee f2
     LEFT JOIN system.sys_category sc2 ON f2.fee_payment_method_id = sc2.id
     WHERE sc2.code = '02'
       AND f2.site_id = f.site_id
       AND f2.fee_date = f.fee_date) AS transferAmount,
    0 AS posAmount,
    SUM(f.fee_ins_payment) AS insuranceAmount
FROM hms.fee f
WHERE f.site_id = :#{#siteId}
  AND f.fee_date BETWEEN :#{#fromDate} AND :#{#toDate}
GROUP BY f.site_id, f.fee_date
ORDER BY f.fee_date;
    """,
        nativeQuery = true
    )
    fun getDataBC011TongThu(
        siteId: UUID?,
        fromDate: LocalDate?,
        toDate: LocalDate?
    ): List<BC011TongThuRes>

    @Query(
        """
    SELECT TO_CHAR(f.fee_date, 'DD/MM/YYYY') AS feeDate,
       r.code              AS registerCode,
       f.fee_number        AS feeNumber,
       p.full_name         AS patientName,
       sc.name             AS feePaymentMethod,
       f.fee_payment_total AS feePaymentTotal,
       f.fee_discount      AS feeDisCount,
       f.fee_refund        AS feeRefund,
       f.fee_payment       AS feePayment,
       f.fee_ins_payment   AS feeInsPayment,
       discount.name       AS discountReason,
       sc1.name            AS insuranceCompany,
       f.fee_paymentvat    AS feePaymentVAT,
       f.description       AS description,
       se1.full_name       AS feeEmp,
       se2.full_name       AS feePaymentEmp

FROM hms.fee f
         LEFT JOIN hms.register r ON f.register_id = r.id
         LEFT JOIN hms.patient p ON f.pid = p.id
         LEFT JOIN system.sys_category sc ON f.fee_payment_method_id = sc.id
         LEFT JOIN hms.fee_discount fd ON f.fee_discount_id = fd.id
         LEFT JOIN system.sys_category discount ON fd.discount_reason = discount.id
         LEFT JOIN system.sys_employee se1 ON f.fee_emp = se1.id
         LEFT JOIN system.sys_employee se2 ON f.fee_payment_emp = se2.id
         LEFT JOIN system.sys_category sc1 ON r.ins_id = sc1.id

WHERE (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
	    AND (
            -- null
            CAST(:#{#search.feePaymentEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                    WHERE se.id = f.fee_payment_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentEmp} AS text) <> 'all'
                AND f.fee_payment_emp =
                    CAST(CAST(:#{#search.feePaymentEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feeEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feeEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                      WHERE se.id = f.fee_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feeEmp} AS text) <> 'all'
                AND f.fee_emp =
                    CAST(CAST(:#{#search.feeEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feePaymentMethod} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentMethod} AS text) = 'all'
                AND EXISTS (
                        SELECT 1
                        FROM system.sys_category sc
                        JOIN system.sys_group_category sgc 
                            ON sgc.id = sc.group_id
                        WHERE sc.id = f.fee_payment_method_id
                          AND sgc.code = 'PAYMENT_METHOD'
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentMethod} AS text) <> 'all'
                AND f.fee_payment_method_id =
                    CAST(CAST(:#{#search.feePaymentMethod} AS text) AS uuid)
            )
        )
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.feeNumber},null) is null or f.fee_number  ILIKE CONCAT('%', lower(:#{#search.feeNumber}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
  
  
    ORDER BY f.fee_time
    """,
        countQuery = """
        SELECT COUNT(*)
        FROM hms.fee f
         LEFT JOIN hms.register r ON f.register_id = r.id
         LEFT JOIN hms.patient p ON f.pid = p.id
        WHERE (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
          AND (
            -- null
            CAST(:#{#search.feePaymentEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                    WHERE se.id = f.fee_payment_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentEmp} AS text) <> 'all'
                AND f.fee_payment_emp =
                    CAST(CAST(:#{#search.feePaymentEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feeEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feeEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                      WHERE se.id = f.fee_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feeEmp} AS text) <> 'all'
                AND f.fee_emp =
                    CAST(CAST(:#{#search.feeEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feePaymentMethod} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentMethod} AS text) = 'all'
                AND EXISTS (
                        SELECT 1
                        FROM system.sys_category sc
                        JOIN system.sys_group_category sgc 
                            ON sgc.id = sc.group_id
                        WHERE sc.id = f.fee_payment_method_id
                          AND sgc.code = 'PAYMENT_METHOD'
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentMethod} AS text) <> 'all'
                AND f.fee_payment_method_id =
                    CAST(CAST(:#{#search.feePaymentMethod} AS text) AS uuid)
            )
        )
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.feeNumber},null) is null or f.fee_number  ILIKE CONCAT('%', lower(:#{#search.feeNumber}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
    """,
        nativeQuery = true
    )
    fun getDataBC012ChiTietPhieuThu(
        siteId: UUID?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        search: SearchReceiptDetailsRequest,
    ): List<BC012ChiTietPhieuThuRes>

    @Query(
        """
    SELECT TO_CHAR(f.fee_time, 'DD/MM/YYYY') AS feeDate,
       r.code                            AS registerCode,
       p.code                            AS patientCode,
       p.full_name                       AS patientName,
       f.fee_number                      AS feeNumber,
       sg.name                           AS serviceGroupName,
       ss.name                           as serviceName,
       fd.quantity                       AS quantity,
       fd.fee_price_base                 AS feePriceBase,
       rs.additional_fee                 AS surcharge, -- phu thu
       fd.fee_insurance_amount           AS insuranceAmount,
       fd.fee_total_revenue              AS feeTotalRevenue,
       fd.fee_total_amount               AS feeTotalAmount,
       fd.fee_discount                   AS feeDiscount,
       0                                 AS deduction, -- chiết khấu
       CASE
           WHEN fd.fee_total_revenue = 0 THEN 0
           ELSE fd.fee_discount * 100 / fd.fee_total_revenue
           END                           AS reductionRate,
       discount.name                     AS discountReason,
       hfd.discount_ref_no               AS discountRefNo,
       CASE WHEN payment_method.code = '01' THEN fd.fee_total_paid END AS cashAmount,
       CASE WHEN payment_method.code = '02' THEN fd.fee_total_paid END AS transferAmount,
       CASE WHEN payment_method.code = '03' THEN fd.fee_total_paid END AS walletAmount,
       CASE WHEN payment_method.code NOT IN ('01', '02', '03') THEN fd.fee_total_paid END AS otherAmount,
       fd.fee_outstanding_amount         AS feeOutstandingAmount,
       payment_method.name               AS feePaymentMethod,
       fd.fee_total_paid                 AS feeTotalPaid,
       (SELECT si.name FROM system.sys_insurance si WHERE r.is_insurance = TRUE AND f.is_insurance = TRUE AND r.ins_id = si.id) AS insuranceName,
       (SELECT hr.code
        FROM hms.register hr
        WHERE hr.patient_id = p.id
        ORDER BY hr.register_date
        LIMIT 1)                         AS registerCodeFirst,
       resource_visit.name               AS resourceVisit,
       sf.name                           AS resourceUser,
       spec.name                         AS specName,
       sale.name                         AS saleName,
       user_order.full_name              AS userOrder,
       user_service.full_name            AS userService,
       user_additional.full_name         AS userAdditional,
       scc.contract_number               AS contractNumber,
       combo.name                        AS comboName,
       f.description                     AS description

FROM hms.fee_detail fd
         LEFT JOIN hms.register_service rs ON fd.fee_item_id = rs.id
         LEFT JOIN hms.fee f ON fd.fee_id = f.id
         LEFT JOIN hms.register r ON f.register_id = r.id
         LEFT JOIN hms.register_order ro ON fd.register_order_number = ro.register_order_number
         LEFT JOIN hms.patient p ON f.pid = p.id
         LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
         LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
         LEFT JOIN system.sys_category payment_method ON f.fee_payment_method_id = payment_method.id
         LEFT JOIN hms.fee_discount hfd ON f.fee_discount_id = hfd.id
         LEFT JOIN system.sys_category discount ON hfd.discount_reason = discount.id
         LEFT JOIN system.sys_category resource_visit ON r.resource_visit = resource_visit.id
         LEFT JOIN system.sys_employee user_order ON rs.user_order = user_order.id
         LEFT JOIN system.sys_employee user_service ON rs.user_service = user_service.id
         LEFT JOIN system.sys_employee user_additional ON ro.user_additional = user_additional.id
         LEFT JOIN system.sys_employee_partner_org epo ON r.resource_user = epo.partner_id
         LEFT JOIN system.sys_facility sf ON epo.org_id = sf.id
         LEFT JOIN system.sys_category spec ON epo.spec_id = spec.id
         LEFT JOIN system.sys_employee_partner_sale eps ON r.resource_user = eps.partner_id
         LEFT JOIN system.sys_employee sale ON eps.employee_id = sale.id
         LEFT JOIN hms.service_combo_customer scc ON fd.combo_id = scc.id
         LEFT JOIN system.sys_service_combo combo ON scc.combo_id = combo.id
WHERE rs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status )

AND (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
              AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
              AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
              
              AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
              AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
              
          AND (
            -- null
            CAST(:#{#search.serviceGroupName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceGroupName} AS text) = 'all'
                 AND sg.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceGroupName} AS text) <> 'all'
                AND rs.service_group_id =
                    CAST(CAST(:#{#search.serviceGroupName} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.serviceName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceName} AS text) = 'all'
                 AND ss.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceName} AS text) <> 'all'
                AND rs.service_id =
                    CAST(CAST(:#{#search.serviceName} AS text) AS uuid)
            )
          )
          
           AND (
            -- null
            CAST(:#{#search.resourceVisit} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.resourceVisit} AS text) = 'all'
                 AND resource_visit.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.resourceVisit} AS text) <> 'all'
                AND r.resource_visit =
                    CAST(CAST(:#{#search.resourceVisit} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userOrder} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userOrder} AS text) = 'all'
                 AND user_order.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userOrder} AS text) <> 'all'
                AND rs.user_order =
                    CAST(CAST(:#{#search.userOrder} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userAdditional} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userAdditional} AS text) = 'all'
                 AND user_additional.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userAdditional} AS text) <> 'all'
                AND ro.user_additional =
                    CAST(CAST(:#{#search.userAdditional} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userService} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userService} AS text) = 'all'
                 AND user_service.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userService} AS text) <> 'all'
                AND rs.user_service =
                    CAST(CAST(:#{#search.userService} AS text) AS uuid)
            )
          )
  
ORDER BY r.register_date
    """,
        nativeQuery = true
    )
    fun getDataBCDoanhThuDVChiTiet(
        siteId: UUID?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        feeStatus: FeeStatus = FeeStatus.PAID,
        search: SearchServiceRevenueDetailsRequest
    ): List<BCDoanhThuDVChiTietRes>

    @Query(
        """
    SELECT siteId,
       createDate,
       SUM(returnAmount)                 AS returnAmount,
       SUM(expenseAmount)                AS expenseAmount,
       SUM(returnAmount + expenseAmount) AS amount
FROM (
         -- Tổng chi từ bảng fee_return
         SELECT fr.site_id                                   AS siteId,
                TO_CHAR(DATE(fee_return_time), 'DD/MM/YYYY') AS createDate,
                SUM(fr.fee_return)                           AS returnAmount,
                0                                            AS expenseAmount
         FROM hms.fee_return fr
                  LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
         WHERE fee_return_time BETWEEN :#{#fromDate} AND :#{#toDate}
         GROUP BY fr.site_id, DATE (fee_return_time)

         UNION ALL

         -- Tổng chi từ bảng fee_expense
         SELECT site_id AS siteId,
             TO_CHAR(DATE(date), 'DD/MM/YYYY') AS createDate,
             0 AS returnAmount,
             SUM(total) AS expenseAmount
         FROM hms.fee_expense
         WHERE date BETWEEN :#{#fromDate} AND :#{#toDate}
         GROUP BY site_id, DATE (date)) t
WHERE siteId = :#{#siteId}
GROUP BY siteId, createDate
ORDER BY TO_DATE(createDate, 'DD/MM/YYYY')
    """,
        nativeQuery = true
    )
    fun getDataBC013TongChi(
        siteId: UUID?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): List<BC013TongChiRes>

    @Query(
        """
    SELECT siteId,
       date,
       createdAt,
       code,
       guestOrEmployeeCode,
       customerName,
       fullAddress,
       description,
       amount
FROM ( SELECT fr.site_id                                AS siteId,
       TO_CHAR(fr.fee_return_time, 'DD/MM/YYYY') AS date,
       TO_CHAR(fr.created_at, 'DD/MM/YYYY')      AS createdAt,
       fr.return_no                              AS code,
       p.code                                    AS guestOrEmployeeCode,
       p.full_name                               AS customerName,
       sd.code                                   AS departmentCode,
       p.full_address                            AS fullAddress,
       sc.name                                   AS description,
       fr.fee_return                             AS amount
FROM hms.fee_return fr
         LEFT JOIN hms.patient p ON fr.patient_id = p.id
         LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
         LEFT JOIN system.sys_department sd ON se.department_id = sd.id
         LEFT JOIN system.sys_category sc ON fr.fee_return_reason = sc.id
        WHERE (coalesce(:#{#search.fromDate},null) is null or fr.fee_return_time >= :#{#search.fromDate})
        AND (coalesce(:#{#search.toDate},null) is null or fr.fee_return_time <= :#{#search.toDate})

UNION ALL

SELECT fe.site_id                       AS siteId,
       TO_CHAR(fe.date, 'DD/MM/YYYY')   AS date,
       TO_CHAR(fe.created_at, 'DD/MM/YYYY')        AS createdAt,
       fe.code                          AS code,
       COALESCE(p.code, e.code)         AS guestOrEmployeeCode,
       fe.received_name                 AS customerName,
       d.code                           AS departmentCode,
       COALESCE(p.full_address, d.name) AS fullAddress,
       fe.note                          AS description,
       fe.total                         AS amount
FROM hms.fee_expense fe
         LEFT JOIN hms.patient p
                   ON fe.type = 'PATIENT' AND p.id = fe.received_id
         LEFT JOIN system.sys_employee e
                   ON fe.type = 'INTERNAL' AND e.id = fe.received_id
         LEFT JOIN system.sys_department d
                   ON fe.type = 'INTERNAL' AND e.department_id = d.id
        WHERE (coalesce(:#{#search.fromDate},null) is null or fe.date >= :#{#search.fromDate})
        AND (coalesce(:#{#search.toDate},null) is null or fe.date <= :#{#search.toDate})
 ) t
        WHERE (coalesce(:#{#search.siteId},null) is null or siteId = :#{#search.siteId})
        AND (coalesce(:#{#search.code},null) is null or code ILIKE CONCAT('%', lower(:#{#search.code}), '%'))
        AND (coalesce(:#{#search.patientName},null) is null or customerName ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))

ORDER BY TO_DATE(createdAt, 'DD/MM/YYYY')
    """,
        nativeQuery = true
    )
    fun getDataBC014ChiTietPhieuChi(
        siteId: UUID?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        search: SearchPaymentDetailsRequest
    ): List<BC014ChiTietPhieuChiRes>

    @Query(
        """
    SELECT TO_CHAR(f.fee_time, 'DD/MM/YYYY') AS feeDate,
       r.code                            AS registerCode,
       p.code                            AS patientCode,
       p.full_name                       AS patientName,
       p.phone_number                    AS phoneNumber,
       gender.name                       AS gender,
       TO_CHAR(p.date_of_birth, 'DD/MM/YYYY')  AS dateOfBirth,
       r.age                             AS age,
       p.full_address                    AS fullAddress,
       sg.name                           AS serviceGroupName,
       ss.name                           as serviceName,
       fd.quantity                       AS quantity,
       fd.fee_price_base                 AS feePriceBase,
       fd.fee_total_revenue              AS feeTotalRevenue,
       fd.fee_total_revenue              AS unrealizedRevenue

FROM hms.fee_detail fd
         LEFT JOIN hms.fee f ON fd.fee_id = f.id
         LEFT JOIN hms.register_service rs ON fd.fee_item_id = rs.id
         LEFT JOIN hms.register r ON rs.register_id = r.id
         LEFT JOIN hms.patient p ON r.patient_id = p.id AND f.pid = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
WHERE rs.status = cast(:#{#registerServiceStatus.name} as hms.register_service_status )
  and rs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status )
  
 AND (coalesce(:#{#search.siteId},null) is null or fd.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
          
          AND (
            -- null
            CAST(:#{#search.serviceGroupName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceGroupName} AS text) = 'all'
                 AND sg.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceGroupName} AS text) <> 'all'
                AND rs.service_group_id =
                    CAST(CAST(:#{#search.serviceGroupName} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.serviceName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceName} AS text) = 'all'
                 AND ss.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceName} AS text) <> 'all'
                AND rs.service_id =
                    CAST(CAST(:#{#search.serviceName} AS text) AS uuid)
            )
          )

ORDER BY f.fee_time
    """,
        nativeQuery = true
    )
    fun getDataBC023DTChuaThucHien(
        siteId: UUID?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        registerServiceStatus: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
        feeStatus: FeeStatus = FeeStatus.PAID,
        search: SearchUnearnedRevenueRequest
    ): List<BC023DTChuaThucHienRes>

    @Query(
        """
    SELECT name
from system.sys_site
where id = :siteId
    """,
        nativeQuery = true
    )
    fun getSiteName(
        siteId: UUID?
    ): String

    @Query(
        value = """
       WITH all_data AS (
    -- Dữ liệu từ register
    SELECT hr.code                       AS registerCode,
           hp.code                       AS customerCode,
           hp.id                         AS patientId,
           hp.full_name                  AS customerName,
           hp.year_of_birth              AS yearOfBirth,
           requestType.name              AS requestType,
           hr.id                         AS registerId,
           NULL::uuid                    AS serviceComboCustomerId,
           SUM(hrs.price * hrs.quantity) AS amountWaiting,
           hr.register_date              AS receptionDate,
           'Thu phí dịch vụ'             AS revenueType,
           hr.site_id                    AS siteId
    FROM hms.register_service hrs
             JOIN hms.register hr ON hrs.register_id = hr.id
             JOIN hms.patient hp ON hr.patient_id = hp.id
             JOIN system.sys_category requestType ON hr.register_type = requestType.id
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
             requestType.name,
             hr.id,
             hr.register_date,
             hr.site_id

    UNION ALL

    -- Dữ liệu từ service_combo_customer
    SELECT DISTINCT CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.code END AS registerCode,
                    hp.code                                                                                                                                   AS customerCode,
                    hp.id                                                                                                                                     AS patientId,
                    hp.full_name                                                                                                                              AS customerName,
                    hp.year_of_birth                                                                                                                          AS yearOfBirth,
                    null                                                                                                                                      AS requestType,
                    CASE WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status ) THEN NULL ELSE hr.id END   AS registerId,
                    cc.id                                                                                                                                     AS serviceComboCustomerId,
                    CASE
                        WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusUnPaid.name} as hms.customer_payment_status )
                            THEN cc.price_sell
                        WHEN cc.payment_status = cast(:#{#customerComboPaymentStatusPaid.name} as hms.customer_payment_status )
                            THEN (SELECT SUM(
                                                 CASE
                                                     WHEN rs.is_combo = TRUE THEN 0
                                                     ELSE rs.price * rs.quantity
                                                     END
                                         )
                                  FROM hms.register_service rs
                                  WHERE rs.combo_id = cc.id
                                    AND rs.register_id = hr.id
                                    AND rs.is_deleted = FALSE)
                        ELSE 0
                        END                                                                                                                                   AS amountWaiting,
                    cc.contract_time                                                                                                                          AS receptionDate,
                    'Thu gói'                                                                                                                                 AS revenueType,
                    cc.site_id                                                                                                                                AS siteId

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
SELECT
    registerCode,
    customerCode,
    patientId,
    customerName,
    yearOfBirth,
    requestType,
    registerId,
    serviceComboCustomerId,
    amountWaiting,
    to_char(receptionDate, 'DD/MM/YYYY') AS receptionDate,
    revenueType,
    siteId
FROM all_data
WHERE 1 = 1
  AND (coalesce(:#{#searchModel?.customerCode}, null) IS NULL OR
       lower(customerCode) LIKE concat('%', lower(:#{#searchModel?.customerCode}), '%'))
  AND (coalesce(:#{#searchModel?.registerCode}, null) IS NULL OR
       lower(registerCode) LIKE concat('%', lower(:#{#searchModel?.registerCode}), '%'))
  AND (coalesce(:#{#searchModel?.customerName}, null) IS NULL OR
       lower(customerName) LIKE concat('%', lower(:#{#searchModel?.customerName}), '%'))
  AND (
    coalesce(:#{#searchModel?.acceptFromDate}, null) IS NULL
        OR receptionDate >= TO_TIMESTAMP(:#{#searchModel?.acceptFromDate}, 'YYYY-MM-DD')
    )
  AND (
    coalesce(:#{#searchModel?.acceptToDate}, null) IS NULL
        OR receptionDate < TO_TIMESTAMP(:#{#searchModel?.acceptToDate}, 'YYYY-MM-DD') + interval '1 day'
    )
  AND (coalesce(:#{#searchModel?.revenueType}, null) IS NULL OR lower(revenueType) = lower(:#{#searchModel?.revenueType}))
  AND (coalesce(:#{#searchModel?.requestType}, null) IS NULL OR requestType = :#{#searchModel?.requestType})
  AND (coalesce(:#{#siteId}, null) IS NULL OR siteId = :#{#siteId})
ORDER BY all_data.receptionDate DESC
    """, nativeQuery = true
    )
    fun getDataExportPaymentWaiting(
        search: PaymentWaitingRequestDTO?,
        statusCreated: RegisterServiceStatus = RegisterServiceStatus.CREATED,
        statusPending: RegisterServiceStatus = RegisterServiceStatus.PENDING_PAYMENT,
        registerPaymentStatusUnPaid: FeeStatus = FeeStatus.UNPAID,
        customerComboPaymentStatusUnPaid: CustomerPaymentStatus = CustomerPaymentStatus.UNPAID,
        customerComboPaymentStatusPaid: CustomerPaymentStatus = CustomerPaymentStatus.PAID,
    ): List<PaymentWaitingResponse>

    @Query(
        value = """
            SELECT t.customerCode,
       t.registerCode,
       t.customerName,
       t.yearOfBirth,
       to_char(t.transactionDate, 'DD/MM/YYYY') AS transactionDate,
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
                f.fee_date          AS transactionDate,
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
            AND (coalesce(:#{#siteId}, NULL) IS NULL OR siteId = :#{#siteId})
            AND (
            coalesce(:#{#searchModel.transactionFromDate}, null) IS NULL
            OR transactionDate >= TO_TIMESTAMP(:#{#searchModel.transactionFromDate}, 'YYYY-MM-DD')  
            )
            AND (
            coalesce(:#{#searchModel.transactionToDate}, null) IS NULL
            OR transactionDate < TO_TIMESTAMP(:#{#searchModel.transactionToDate}, 'YYYY-MM-DD') + interval '1 day'
            )
        
        """, nativeQuery = true
    )
    fun getDataExportTransactionHistory(
        searchModel: TransactionHistorySearchModel?,
        siteId: UUID?,
        feeExpenseType: FeeTypeExpense?,
        feeCashOtherType: FeeCashOtherType?,
    ): List<FeeResponseSearchDataModel>

    @Query(
        value = """
        SELECT si.id                     AS serviceInsuranceId,
       hp.code                   AS patientCode,
       hr.code                   AS registerCode,
       hp.full_name              AS patientName,
       hp.year_of_birth          AS yearOfBirth,
       to_char(si.created_at, 'DD/MM/YYYY')             AS createdAt,
       si.total_insurance_amount AS totalInsuranceAmount,
       se.full_name              AS employee,
       f.fee_number              AS feeNumber,
       fee_type_map.name         AS feeType

FROM hms.service_insurance si
         LEFT JOIN hms.register hr ON si.register_id = hr.id
         LEFT JOIN hms.patient hp ON si.patient_id = hp.id
         LEFT JOIN system.sys_user su ON si.created_by = su.id
         LEFT JOIN
         system.sys_employee se ON su.employee_id = se.id
         LEFT JOIN system.sys_category gender on hp.gender = gender.id
         LEFT JOIN hms.fee f ON si.fee_id = f.id
         LEFT JOIN (VALUES ('T', 'Thu dịch vụ chỉ định'),
                                    ('A', 'Tạm ứng'),
                                    ('H', 'Hoàn trả'),
                                    ('G', 'Thu gói'),
                                    ('P', 'Thu thuốc')) AS fee_type_map(type, name)
                            ON f.fee_type::text = fee_type_map.type
WHERE hr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND (coalesce(:#{#searchModel.registerCode}, null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
  AND (coalesce(:#{#searchModel.patientName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.patientName}), '%'))
  AND (coalesce(:#{#searchModel.gender}, null) IS NULL OR hp.gender = :#{#searchModel.gender})
    AND (coalesce(:#{#siteId}, null) IS NULL OR si.site_id = :#{#siteId})
  AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_TIMESTAMP(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= TO_TIMESTAMP(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.fromDatePayment}, null) IS NULL OR si.created_at >= TO_TIMESTAMP(:#{#searchModel.fromDatePayment}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.toDatePayment}, null) IS NULL OR si.created_at <= TO_TIMESTAMP(:#{#searchModel.toDatePayment}, 'YYYY-MM-DD HH24:MI:SS'))

ORDER BY si.created_at DESC
        """, nativeQuery = true
    )
    fun getDataExportServiceInsurance(
        searchModel: ServiceInsuranceSearchModel?,
        siteId: UUID?,
    ): List<ServiceInsuranceSearchDataModel>

    @Query(
        value = """
       SELECT fr.id         AS feeReturnId,
       hp.full_name         AS customerName,
       fr.return_no         AS returnNo,
       fr.fee_return        AS feeReturn,
       feeReturnReason.name AS feeReturnReason,
       typeReturn.name      AS typeReturn,
       se.full_name         AS employee

FROM hms.fee_return fr
         LEFT JOIN hms.patient hp ON fr.patient_id = hp.id
         LEFT JOIN hms.register hr ON fr.register_id = hr.id
         LEFT JOIN
     system.sys_employee se ON fr.employee_id = se.id
     LEFT JOIN system.sys_category feeReturnReason ON fr.fee_return_reason = feeReturnReason.id
     LEFT JOIN system.sys_category typeReturn ON fr.type_return = typeReturn.id
WHERE fr.is_active = TRUE
  AND fr.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND (coalesce(:#{#searchModel.returnNo}, null) is null or
       lower(fr.return_no) like concat('%', lower(:#{#searchModel.returnNo}), '%'))
  AND (coalesce(:#{#searchModel.returnFromDate}, null) IS NULL OR fr.fee_return_time >= TO_TIMESTAMP(:#{#searchModel.returnFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.returnToDate}, null) IS NULL OR fr.fee_return_time <= TO_TIMESTAMP(:#{#searchModel.returnToDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND (coalesce(:#{#searchModel.customerCode}, null) is null or
       lower(hp.code) like concat('%', lower(:#{#searchModel.customerCode}), '%'))
  AND (coalesce(:#{#searchModel.customerName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.customerName}), '%'))
  AND (coalesce(:#{#searchModel.typeReturn}, null) IS NULL OR fr.type_return = :#{#searchModel.typeReturn})
  AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR hr.request_type = :#{#searchModel.requestType})
ORDER BY fr.fee_return_time DESC;
    """,
        nativeQuery = true
    )
    fun getDataExportLstFeeReturn(
        searchModel: FeeReturnSearchModel?,
        siteId: UUID?,
    ): List<FeeReturnSearchDataModel>

    @Query(
        value = """
       SELECT fd.id                    AS discountId,
       hp.full_name             AS customerName,
       fd.description           AS description,
       fd.discount_total        AS discountTotal,
       fd.discount_reason       AS discountReason,
       sc.name                  AS discountReasonName,
       fd.discount_type         AS discountType,
       discount_method_map.name AS discountMethod,
       se.full_name             AS employee

FROM hms.fee_discount fd
         LEFT JOIN hms.patient hp ON fd.patient_id = hp.id
         LEFT JOIN hms.register hr ON fd.register_id = hr.id
         LEFT JOIN
     system.sys_category sc ON fd.discount_reason = sc.id
         LEFT JOIN (VALUES (1, 'Giá trị'),
                           (2, 'Tỷ lệ')) AS discount_method_map(id, name)
                   ON fd.discount_type = discount_method_map.id
         LEFT JOIN
     system.sys_employee se ON fd.employee_id = se.id
WHERE fd.is_active = TRUE
  AND fd.is_deleted = FALSE
  AND hp.is_deleted = FALSE
    AND
(coalesce(:#{#searchModel.discountNo}, null) is null or lower(fd.discount_no) like concat('%',lower(:#{#searchModel.discountNo}),'%'))
    AND
(coalesce(:#{#searchModel.discountFromDate}, null) IS NULL OR fd.fee_discount_time >= TO_TIMESTAMP(:#{#searchModel.discountFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
AND
(coalesce(:#{#searchModel.discountToDate}, null) IS NULL OR fd.fee_discount_time <= TO_TIMESTAMP(:#{#searchModel.discountToDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND
(coalesce(:#{#searchModel.customerCode}, null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
AND
(coalesce(:#{#searchModel.customerName}, null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.customerName}),'%'))
AND (coalesce(:#{#searchModel.discountMethod}, null) IS NULL OR fd.discount_method = :#{#searchModel.discountMethod}) 
AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR hr.request_type = :#{#searchModel.requestType}) 
AND (coalesce(:#{#siteId}, null) IS NULL OR fd.site_id = :#{#siteId}) 
ORDER BY fd.fee_discount_time DESC;
    """,
        nativeQuery = true
    )
    fun getDataExportLstFeeDiscount(
        searchModel: DiscountSearchModel?,
        siteId: UUID?,
    ): List<FeeDiscountSearchDataModel>

    @Query(
        """
       SELECT f.fee_number                                                  AS feeNumber,
       f.id                                                          AS feeId,
       hp.code                                                       AS customerCode,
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
       f.fee_date                                                    AS feeDate,
       f.fee_discount                                                AS feeDiscount
FROM hms.service_insurance si
         LEFT JOIN hms.fee f ON si.fee_id = f.id
         LEFT JOIN hms.patient hp ON si.patient_id = hp.id
         LEFT JOIN hms.register hr ON si.register_id = hr.id
         LEFT JOIN system.sys_site ss ON si.site_id = ss.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id and gender.is_active = TRUE AND gender.is_deleted = FALSE
WHERE si.id = :serviceInsuranceId
    """, nativeQuery = true
    )
    fun getDataInfoPrintServiceInsuranceStatement(
        serviceInsuranceId: UUID?
    ): FeePrintRes

    @Query(
        """
       SELECT sid.id           AS serviceInsuranceDetailId,
       sid.register_id         AS registerId,
       sid.register_service_id AS registerServiceId,
       sid.insurance_rate      AS insuranceRate,
       sid.insurance_amount    AS insuranceAmount,
       rs.service_group_id     AS serviceGroupId,
       sg.name                 AS serviceGroupName,
       ss.name                 AS serviceName,
       rs.price                AS price,
       rs.quantity             AS quantity,
       rs.price * rs.quantity  AS intoMoney
FROM hms.service_insurance_detail sid
         INNER JOIN hms.register_service rs ON sid.register_service_id = rs.id AND sid.register_id = rs.register_id AND
                                               sid.service_id = rs.service_id
         LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
WHERE sid.service_insurance_id = :serviceInsuranceId
    """, nativeQuery = true
    )
    fun getLstServiceInsuranceDetailByServiceInsuranceId(serviceInsuranceId: UUID): List<ServiceInsuranceDetailPrintRes>

    @Query(
        """
       SELECT hp.code                                 AS customerCode,
       hr.code                                 AS registerCode,
       hp.full_name                            AS customerName,
       gender.name                             AS gender,
       hr.age                                  AS age,
       hp.phone_number                         AS phoneNumber,
       hp.full_address                         AS fullAddress,
       TO_CHAR(hr.register_date, 'DD/MM/YYYY') AS registerDate,
       ss.name                                 AS siteName,
       ss.full_add                             AS siteAddress,
       ss.phone_number                         AS sitePhone,
       ss.email                                AS siteEmail,
       ss.fax_number                           AS siteFax,
       SUM(rs.quantity * rs.price)             AS totalMoney,
       ec.definitive_diagnosis                 AS diagnosis,
       ec.treatment_conclusion                 AS conclusion,
       insurance.name                          AS insurance,
       pis.number                              AS insuranceNumber

FROM hms.register hr
         LEFT JOIN hms.patient hp ON hr.patient_id = hp.id
         LEFT JOIN system.sys_site ss ON hr.site_id = ss.id
         LEFT JOIN system.sys_category gender
                   ON hp.gender = gender.id
                       AND gender.is_active = TRUE
                       AND gender.is_deleted = FALSE
         LEFT JOIN hms.register_service rs ON hr.id = rs.register_id AND (rs.fee_status IS NULL OR rs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status))
         LEFT JOIN hms.exam e ON hr.id = e.register_id
         LEFT JOIN hms.exam_conclusion ec ON e.id = ec.exam_id
         LEFT JOIN hms.patient_insurance pis ON hp.id = pis.patient_id AND hr.id = pis.register_id
         LEFT JOIN system.sys_category insurance ON pis.brand = insurance.id
WHERE hr.id = :registerId
GROUP BY hp.code, hr.code, hp.full_name, gender.name, hr.age, hp.phone_number,
         hp.full_address, hr.register_date, ss.name, ss.full_add, ss.phone_number, ss.email, ss.fax_number,
         ec.definitive_diagnosis, ec.treatment_conclusion, insurance.name, pis.number
    """, nativeQuery = true
    )
    fun getDataExportStatementInsurancePending(registerId: UUID?, feeStatus: FeeStatus): InsuranceStatementPendingConfirm

    @Query(
        """
       SELECT hrs.id                                                               AS registerServiceId,
       hrs.service_group_id                                                 AS serviceGroupId,
       sg.name                                                              AS serviceGroupName,
       ss.name                                                              AS serviceName,
       hrs.price                                                            AS price,
       hrs.quantity                                                         AS quantity,
       hrs.price * hrs.quantity                                             AS intoMoney,
       COALESCE(sid.insurance_amount, 0)                                    AS insuranceAmount,
       (hrs.price * hrs.quantity - COALESCE(sid.insurance_amount, 0))       AS patientAmount
FROM hms.register_service hrs
         LEFT JOIN system.sys_service_group sg ON hrs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
         LEFT JOIN hms.service_insurance_detail sid ON hrs.id = sid.register_service_id
WHERE hrs.register_id = :registerId
  AND hrs.is_deleted = FALSE
  AND hrs.is_active = TRUE
  AND hrs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status)
    """, nativeQuery = true
    )
    fun getLstRegisterServicePendingInsuranceByRegisterId(registerId: UUID?, feeStatus: FeeStatus): List<RegisterServicePendingInsurance>

    @Query(
        """
    SELECT name
from hms.promotion_program
where id = :promotionProgramId
    """,
        nativeQuery = true
    )
    fun getPromotionProgramName(
        promotionProgramId: UUID?
    ): String

    @Query(
        value = """
        SELECT fd.id                           AS feeDetailId,
        TO_CHAR(r.register_date, 'DD/MM/YYYY') AS registerDate,
       r.code                                  AS registerCode,
       p.code                                  AS patientCode,
       p.full_name                             AS patientName,
       p.phone_number                          AS phoneNumber,
       gender.name                             AS gender,
       p.year_of_birth                         AS yearOfBirth,
       r.age                                   AS age,
       p.full_address                          AS fullAddress,
       sg.name                                 AS groupServiceName,
       ss.name                                 AS serviceName,
       fd.quantity                             AS quantity,
       fd.fee_price_base                       AS feePriceBase,
       fd.fee_total_revenue                    AS feeTotalRevenue,
       (rs.cost + rs.additional_fee)           AS costAndAdditionalFee,
       fd.fee_discount                         AS feeDiscount,
       (fd.fee_discount / fd.fee_total_amount) AS discountRate,
       discount.name                           AS discountReason,
       fdi.discount_ref_no                     AS discountRefNo,
       fd.fee_total_amount                     AS feeTotalAmount,
       pp.name                                 AS promotionProgramName


FROM hms.fee_detail fd
         LEFT JOIN hms.fee f on f.id = fd.fee_id
         LEFT JOIN hms.patient p ON f.pid = p.id
         LEFT JOIN hms.register r ON f.register_id = r.id
         JOIN hms.register_service rs ON fd.fee_item_id = rs.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
         LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
         LEFT JOIN hms.fee_discount fdi ON f.fee_discount_id = fdi.id
         LEFT JOIN system.sys_category discount ON fdi.discount_reason = discount.id
         LEFT JOIN (
    -- Nhánh VOUCHER
    SELECT fdi1.id as fdi_id,
           pv.program_id
    FROM hms.fee_discount fdi1
             JOIN hms.voucher_serial vs ON fdi1.discount_ref = vs.id
             JOIN hms.voucher v ON vs.voucher_id = v.id
             JOIN hms.promotion_voucher pv ON v.id = pv.voucher_id
    WHERE fdi1.discount_reason_code = 'VOUCHER'

    UNION ALL

    -- Nhánh MEMBERSHIP
    SELECT fdi2.id as fdi_id,
           pm.program_id
    FROM hms.fee_discount fdi2
             JOIN hms.membership_serial ms ON fdi2.discount_ref = ms.id
             JOIN hms.membership_card mc ON ms.membership_id = mc.id
             JOIN hms.promotion_membership pm ON mc.id = pm.membership_card_id
    WHERE fdi2.discount_reason_code = 'MEMBERSHIP_CARD') discount_program ON discount_program.fdi_id = fdi.id
         INNER JOIN hms.promotion_program pp ON pp.id = discount_program.program_id
WHERE pp.id = :promotionProgramId
ORDER BY fd.created_at DESC
        """, nativeQuery = true
    )
    fun getDataExportReportPromotionProgram(promotionProgramId: UUID): List<ReportPromotionProgramDataModel>

    @Query(
        value = """
       SELECT v.code                                    AS voucherCode,
       v.name                                    AS voucherName,
       pp.name                                   AS promotionProgramName,
       TO_CHAR(pp.effective_date, 'DD/MM/YYYY')  AS effectiveDate,
       TO_CHAR(pp.expire_date, 'DD/MM/YYYY')     AS expireDate,
       sc.name                                   AS applicableObject,
       pp.description                            AS description,
       vp.quantity                               AS quantity,
       COALESCE(vs_stats.used_count, 0)          AS quantityCustomer,
       vp.quantity - COALESCE(vs_stats.used_count, 0) AS inventoryQuantity
FROM hms.voucher v
         INNER JOIN hms.promotion_voucher pv ON v.id = pv.voucher_id
         INNER JOIN hms.promotion_program pp ON pp.id = pv.program_id
         LEFT JOIN system.sys_category sc ON pp.type_id = sc.id
         LEFT JOIN hms.voucher_publish vp ON v.id = vp.voucher_id
         LEFT JOIN (
             SELECT voucher_id, 
                    COUNT(*) AS used_count
             FROM hms.voucher_serial
             WHERE used = TRUE
             GROUP BY voucher_id
         ) vs_stats ON vs_stats.voucher_id = v.id
WHERE v.is_active = TRUE
  AND v.is_deleted = FALSE
  AND pp.is_deleted = FALSE
  AND pp.is_active = TRUE
        """, nativeQuery = true
    )
    fun getDataExportReportVoucherAggregate(): List<ReportVoucherAggregateDataModel>

    @Query(
        value = """
        SELECT r.code          AS registerCode,
       p.code          AS patientCode,
       p.full_name     AS patientName,
       p.phone_number  AS phoneNumber,
       gender.name     AS gender,
       p.year_of_birth AS yearOfBirth,
       r.age           AS age,
       p.full_address  AS fullAddress,
       vh.payment      AS totalVoucherAmount,
       vs.serial       AS voucherSerial

FROM hms.register r
         LEFT JOIN hms.patient p ON r.patient_id = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         INNER JOIN hms.voucher_history vh ON r.id = vh.register_id
         JOIN hms.voucher_serial vs ON vh.id = vs.voucher_id
WHERE r.is_deleted = FALSE
  AND r.is_active = TRUE
  AND p.is_deleted = FALSE
  AND p.is_active = TRUE
ORDER BY r.created_at DESC
        """, nativeQuery = true
    )
    fun getDataReportVoucherDetail(): List<ReportVoucherDetailDataModel>

    @Query(
        """
       SELECT COUNT(DISTINCT fc.id)
from hms.fee_cancel fc
         INNER JOIN hms.register_service rs ON fc.register_id = rs.register_id
         INNER JOIN hms.fee_cancel_detail fcd ON rs.id = fcd.cancel_item
where fc.register_id = :registerId
  AND rs.is_active = TRUE
  AND rs.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun getCountFeeCancelOfRegister(
        registerId: UUID?
    ): Long

    @Query(
        value = """
        SELECT fd.id                           AS feeDetailId,
        TO_CHAR(r.register_date, 'DD/MM/YYYY') AS registerDate,
       r.code                                  AS registerCode,
       p.code                                  AS patientCode,
       p.full_name                             AS patientName,
       p.phone_number                          AS phoneNumber,
       gender.name                             AS gender,
       p.year_of_birth                         AS yearOfBirth,
       r.age                                   AS age,
       p.full_address                          AS fullAddress,
       sg.name                                 AS groupServiceName,
       ss.name                                 AS serviceName,
       fd.quantity                             AS quantity,
       fd.fee_price_base                       AS feePriceBase,
       fd.fee_total_revenue                    AS feeTotalRevenue,
       (rs.cost + rs.additional_fee)           AS costAndAdditionalFee,
       fd.fee_discount                         AS feeDiscount,
       (fd.fee_discount / fd.fee_total_amount) AS discountRate,
       discount.name                           AS discountReason,
       fdi.discount_ref_no                     AS discountRefNo,
       fd.fee_total_amount                     AS feeTotalAmount,
       pp.name                                 AS promotionProgramName


        FROM hms.fee_detail fd
                 LEFT JOIN hms.fee f on f.id = fd.fee_id
                 LEFT JOIN hms.patient p ON f.pid = p.id
                 LEFT JOIN hms.register r ON f.register_id = r.id
                 JOIN hms.register_service rs ON fd.fee_item_id = rs.id
                 LEFT JOIN system.sys_category gender ON p.gender = gender.id
                 LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
                 LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
                 LEFT JOIN hms.fee_discount fdi ON f.fee_discount_id = fdi.id
                 LEFT JOIN system.sys_category discount ON fdi.discount_reason = discount.id
                 LEFT JOIN (
            -- Nhánh VOUCHER
            SELECT fdi1.id as fdi_id,
                   pv.program_id
            FROM hms.fee_discount fdi1
                     JOIN hms.voucher_serial vs ON fdi1.discount_ref = vs.id
                     JOIN hms.voucher v ON vs.voucher_id = v.id
                     JOIN hms.promotion_voucher pv ON v.id = pv.voucher_id
            WHERE fdi1.discount_reason_code = 'VOUCHER'
        
            UNION ALL
        
            -- Nhánh MEMBERSHIP
            SELECT fdi2.id as fdi_id,
                   pm.program_id
            FROM hms.fee_discount fdi2
                     JOIN hms.membership_serial ms ON fdi2.discount_ref = ms.id
                     JOIN hms.membership_card mc ON ms.membership_id = mc.id
                     JOIN hms.promotion_membership pm ON mc.id = pm.membership_card_id
            WHERE fdi2.discount_reason_code = 'MEMBERSHIP_CARD') discount_program ON discount_program.fdi_id = fdi.id
                 INNER JOIN hms.promotion_program pp ON pp.id = discount_program.program_id
        WHERE pp.id = :promotionProgramId
        ORDER BY fd.created_at DESC
        """, nativeQuery = true
    )
    fun searchReportPromotionProgram(promotionProgramId: UUID, pageable: Pageable): Page<ReportPromotionProgramDataModel>


    @Query(
                """
            SELECT siteId,
               date,
               createdAt,
               code,
               guestOrEmployeeCode,
               customerName,
               fullAddress,
               description,
               amount
        FROM ( SELECT fr.site_id                                AS siteId,
               fr.fee_return_time AS date,
               fr.created_at      AS createdAt,
               fr.return_no                              AS code,
               p.code                                    AS guestOrEmployeeCode,
               p.full_name                               AS customerName,
               sd.code                                   AS departmentCode,
               p.full_address                            AS fullAddress,
               sc.name                                   AS description,
               fr.fee_return                             AS amount
        FROM hms.fee_return fr
                 LEFT JOIN hms.patient p ON fr.patient_id = p.id
                 LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
                 LEFT JOIN system.sys_department sd ON se.department_id = sd.id
                 LEFT JOIN system.sys_category sc ON fr.fee_return_reason = sc.id
        WHERE (coalesce(:#{#search.fromDate},null) is null or fr.fee_return_time >= :#{#search.fromDate})
        AND (coalesce(:#{#search.toDate},null) is null or fr.fee_return_time <= :#{#search.toDate})
        
        UNION ALL
        
        SELECT fe.site_id                       AS siteId,
               fe.date   AS date,
               fe.created_at        AS createdAt,
               fe.code                          AS code,
               COALESCE(p.code, e.code)         AS guestOrEmployeeCode,
               fe.received_name                 AS customerName,
               d.code                           AS departmentCode,
               COALESCE(p.full_address, d.name) AS fullAddress,
               fe.note                          AS description,
               fe.total                         AS amount
        FROM hms.fee_expense fe
                 LEFT JOIN hms.patient p
                           ON fe.type = 'PATIENT' AND p.id = fe.received_id
                 LEFT JOIN system.sys_employee e
                           ON fe.type = 'INTERNAL' AND e.id = fe.received_id
                 LEFT JOIN system.sys_department d
                           ON fe.type = 'INTERNAL' AND e.department_id = d.id
        WHERE (coalesce(:#{#search.fromDate},null) is null or fe.date >= :#{#search.fromDate})
        AND (coalesce(:#{#search.toDate},null) is null or fe.date <= :#{#search.toDate})

         ) t
         
        WHERE (coalesce(:#{#search.siteId},null) is null or siteId = :#{#search.siteId})
        AND (coalesce(:#{#search.code},null) is null or code ILIKE CONCAT('%', lower(:#{#search.code}), '%'))
        AND (coalesce(:#{#search.patientName},null) is null or customerName ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
        
        ORDER BY createdAt 
    """,
    countQuery = """
        SELECT COUNT(*)
        FROM (
            SELECT fr.site_id
            FROM hms.fee_return fr
             LEFT JOIN hms.patient p ON fr.patient_id = p.id
             WHERE (coalesce(:#{#search.fromDate},null) is null or fr.fee_return_time >= :#{#search.fromDate})
              AND (coalesce(:#{#search.toDate},null) is null or fr.fee_return_time <= :#{#search.toDate})
              AND (coalesce(:#{#search.siteId},null) is null or fr.site_id = :#{#search.siteId})
              AND (coalesce(:#{#search.code},null) is null or fr.return_no ILIKE CONCAT('%', lower(:#{#search.code}), '%'))
              AND (coalesce(:#{#search.patientName},null) is null or p.full_name ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))

            UNION ALL

            SELECT fe.site_id
            FROM hms.fee_expense fe
            WHERE (coalesce(:#{#search.fromDate},null) is null or fe.date >= :#{#search.fromDate})
              AND (coalesce(:#{#search.toDate},null) is null or fe.date <= :#{#search.toDate})
              AND (coalesce(:#{#search.siteId},null) is null or fe.site_id = :#{#search.siteId})
              AND (coalesce(:#{#search.code},null) is null or fe.code ILIKE CONCAT('%', lower(:#{#search.code}), '%'))
              AND (coalesce(:#{#search.patientName},null) is null or fe.received_name ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
        ) c
    """,
    nativeQuery = true
    )
    fun searchPaymentReport(
        search: SearchPaymentDetailsRequest,
        pageable: Pageable
    ): Page<BC014ChiTietPhieuChiRes>

    @Query(
        """
            SELECT
            f.site_id AS siteId,
            f.fee_date AS feeDate,
            COALESCE(SUM(f.fee_payment_total), 0) AS feePaymentTotal,
            COALESCE(SUM(f.fee_discount), 0) AS feeDiscount,
            COALESCE(SUM(f.fee_payment), 0) AS feePayment,
            (SELECT COALESCE(SUM(f1.fee_payment), 0)
             FROM hms.fee f1
             LEFT JOIN system.sys_category sc1 ON f1.fee_payment_method_id = sc1.id
             WHERE sc1.code = '01'
               AND f1.site_id = f.site_id
               AND f1.fee_date = f.fee_date) AS cashAmount,
            (SELECT COALESCE(SUM(f2.fee_payment), 0)
             FROM hms.fee f2
             LEFT JOIN system.sys_category sc2 ON f2.fee_payment_method_id = sc2.id
             WHERE sc2.code = '02'
               AND f2.site_id = f.site_id
               AND f2.fee_date = f.fee_date) AS transferAmount,
            0 AS posAmount,
            COALESCE(SUM(f.fee_ins_payment), 0) AS insuranceAmount
        FROM hms.fee f
        WHERE f.site_id = :siteId
          AND f.fee_date BETWEEN :fromDate AND :toDate
        GROUP BY f.site_id, f.fee_date
        ORDER BY f.fee_date
    """,
        countQuery = """
            SELECT COUNT(*)
            FROM (
                SELECT 1
                FROM hms.fee f
                WHERE f.site_id = :siteId
                  AND f.fee_date BETWEEN :fromDate AND :toDate
                GROUP BY f.site_id, f.fee_date
            ) t
    """,
        nativeQuery = true
    )
    fun searchTotalRevenue(
        @Param("siteId") siteId: UUID?,
        @Param("fromDate") fromDate: LocalDate?,
        @Param("toDate") toDate: LocalDate?,
        pageable: Pageable
    ): Page<BC011TongThuRes>


    @Query(
        """
        SELECT
               f.fee_time                        AS feeDate,
               r.code                            AS registerCode,
               p.code                            AS patientCode,
               p.full_name                       AS patientName,
               p.phone_number                    AS phoneNumber,
               gender.name                       AS gender,
               p.date_of_birth                   AS dateOfBirth,
               r.age                             AS age,
               p.full_address                    AS fullAddress,
               sg.name                           AS serviceGroupName,
               ss.name                           as serviceName,
               fd.quantity                       AS quantity,
               fd.fee_price_base                 AS feePriceBase,
               fd.fee_total_revenue              AS feeTotalRevenue,
               fd.fee_total_revenue              AS unrealizedRevenue
        
        FROM hms.fee_detail fd
                 LEFT JOIN hms.fee f ON fd.fee_id = f.id
                 LEFT JOIN hms.register_service rs ON fd.fee_item_id = rs.id
                 LEFT JOIN hms.register r ON rs.register_id = r.id
                 LEFT JOIN hms.patient p ON r.patient_id = p.id AND f.pid = p.id
                 LEFT JOIN system.sys_category gender ON p.gender = gender.id
                 LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
                 LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
        WHERE rs.status = cast(:#{#registerServiceStatus.name} as hms.register_service_status )
          and rs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status )
          
          AND (coalesce(:#{#search.siteId},null) is null or fd.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
          
          AND (
            -- null
            CAST(:#{#search.serviceGroupName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceGroupName} AS text) = 'all'
                 AND sg.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceGroupName} AS text) <> 'all'
                AND rs.service_group_id =
                    CAST(CAST(:#{#search.serviceGroupName} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.serviceName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceName} AS text) = 'all'
                 AND ss.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceName} AS text) <> 'all'
                AND rs.service_id =
                    CAST(CAST(:#{#search.serviceName} AS text) AS uuid)
            )
          )
        
        ORDER BY f.fee_time
    """,
    countQuery = """
        SELECT COUNT(*)
        FROM hms.fee_detail fd
                 LEFT JOIN hms.fee f ON fd.fee_id = f.id
                 LEFT JOIN hms.register_service rs ON fd.fee_item_id = rs.id
                 LEFT JOIN hms.register r ON rs.register_id = r.id
                 LEFT JOIN hms.patient p ON r.patient_id = p.id AND f.pid = p.id
                 LEFT JOIN system.sys_category gender ON p.gender = gender.id
                 LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
                 LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
        WHERE rs.status = CAST(:#{#registerServiceStatus.name} AS hms.register_service_status)
          AND rs.fee_status = CAST(:#{#feeStatus.name} AS hms.fee_status)
          
          AND (coalesce(:#{#search.siteId},null) is null or fd.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
          
          AND (
            -- null
            CAST(:#{#search.serviceGroupName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceGroupName} AS text) = 'all'
                 AND sg.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceGroupName} AS text) <> 'all'
                AND rs.service_group_id =
                    CAST(CAST(:#{#search.serviceGroupName} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.serviceName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceName} AS text) = 'all'
                 AND ss.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceName} AS text) <> 'all'
                AND rs.service_id =
                    CAST(CAST(:#{#search.serviceName} AS text) AS uuid)
            )
          )
    """,
        nativeQuery = true
    )
    fun searchUnearnedRevenue(
        search: SearchUnearnedRevenueRequest,
        pageable: Pageable,
        registerServiceStatus: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
        feeStatus: FeeStatus = FeeStatus.PAID
    ): Page<BC023DTChuaThucHienRes>

    @Query(
        """
        SELECT siteId,
           createDate,
           COALESCE(SUM(returnAmount), 0)                 AS returnAmount,
           COALESCE(SUM(expenseAmount), 0)                AS expenseAmount,
           COALESCE(SUM(returnAmount + expenseAmount), 0) AS amount
        FROM (
             -- Tổng chi từ bảng fee_return
             SELECT fr.site_id                                   AS siteId,
                    DATE(fr.fee_return_time) AS createDate,
                    COALESCE(SUM(fr.fee_return), 0)              AS returnAmount,
                    0                                            AS expenseAmount
             FROM hms.fee_return fr
                      LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
             WHERE fee_return_time BETWEEN :fromDate AND :toDate
             GROUP BY fr.site_id, DATE(fr.fee_return_time)
    
             UNION ALL
    
             -- Tổng chi từ bảng fee_expense
             SELECT site_id AS siteId,
                 DATE (date) AS createDate,
                 0 AS returnAmount,
                 COALESCE(SUM(total), 0) AS expenseAmount
             FROM hms.fee_expense
             WHERE date BETWEEN :fromDate AND :toDate
             GROUP BY site_id, DATE (date)) t
        WHERE siteId = :siteId
        GROUP BY siteId, createDate
        ORDER BY createDate
    """,
    countQuery = """
        SELECT COUNT(*)
        FROM (
             SELECT DATE(fr.fee_return_time) AS createDate
             FROM hms.fee_return fr
             WHERE fr.fee_return_time BETWEEN :fromDate AND :toDate
               AND fr.site_id = :siteId
        
             UNION
        
             SELECT DATE(fe.date) AS createDate
             FROM hms.fee_expense fe
             WHERE fe.date BETWEEN :fromDate AND :toDate
               AND fe.site_id = :siteId
        ) t
    """,
        nativeQuery = true
    )
    fun searchTotalExpense(
        @Param("siteId") siteId: UUID?,
        @Param("fromDate") fromDate: LocalDate?,
        @Param("toDate") toDate: LocalDate?,
        pageable: Pageable,
    ): Page<BC013TongChiRes>

    @Query(
        """
        SELECT siteId,
           date,
           COALESCE(SUM(totalRevenue), 0) AS totalRevenue,
           COALESCE(SUM(totalExpense), 0) AS totalExpense
        FROM (
                 -- Tổng thu từ bảng fee
                 SELECT site_id                            AS siteId,
                        DATE(fee_time)                     AS date,
                        COALESCE(SUM(fee_ins_payment + fee_payment), 0) AS totalRevenue,
                        0                                  AS totalExpense
                 FROM hms.fee
                 WHERE fee_time BETWEEN :fromDate AND :toDate
                 GROUP BY site_id, DATE(fee_time)
        
                 UNION ALL
        
                 -- Tổng thu từ bảng fee_cash_other
                 SELECT site_id    AS siteId,
                        DATE(date) AS date,
                        COALESCE(SUM(total), 0) AS totalRevenue,
                        0          AS totalExpense
                 FROM hms.fee_cash_other
                 WHERE date BETWEEN :fromDate AND :toDate
                 GROUP BY site_id, DATE(date)
        
                 UNION ALL
        
                 -- Tổng chi từ bảng fee_return
                 SELECT fr.site_id            AS siteId,
                        DATE(fee_return_time) AS date,
                        0                     AS totalRevenue,
                        COALESCE(SUM(fr.fee_return), 0)    AS totalExpense
                 FROM hms.fee_return fr
                          LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
                 WHERE fee_return_time BETWEEN :fromDate AND :toDate
                 GROUP BY fr.site_id, DATE(fee_return_time)
        
                 UNION ALL
        
                 -- Tổng chi từ bảng fee_expense
                 SELECT site_id    AS siteId,
                        DATE(date) AS date,
                        0          AS totalRevenue,
                        COALESCE(SUM(total), 0) AS totalExpense
                 FROM hms.fee_expense
                 WHERE date BETWEEN :fromDate AND :toDate
                 GROUP BY site_id, DATE(date)
             ) t
        WHERE siteId = :siteId
        GROUP BY siteId, date
        ORDER BY date
    """,
    countQuery = """
        SELECT COUNT(DISTINCT date)
        FROM (
             SELECT DATE(fee_time) AS date
             FROM hms.fee
             WHERE fee_time BETWEEN :fromDate AND :toDate
               AND site_id = :siteId
        
             UNION ALL
        
             SELECT DATE(date) AS date
             FROM hms.fee_cash_other
             WHERE date BETWEEN :fromDate AND :toDate
               AND site_id = :siteId
        
             UNION ALL
        
             SELECT DATE(fee_return_time) AS date
             FROM hms.fee_return
             WHERE fee_return_time BETWEEN :fromDate AND :toDate
               AND site_id = :siteId
        
             UNION ALL
        
             SELECT DATE(date) AS date
             FROM hms.fee_expense
             WHERE date BETWEEN :fromDate AND :toDate
               AND site_id = :siteId
        ) t
    """,
        nativeQuery = true
    )
    fun searchRevenueExpenseSummary(
        @Param("siteId") siteId: UUID?,
        @Param("fromDate") fromDate: LocalDate?,
        @Param("toDate") toDate: LocalDate?,
        pageable: Pageable,
    ): Page<BC01TongHopThuChiRes>

    @Query(
        """
    SELECT f.fee_date AS feeDate,
               r.code              AS registerCode,
               f.fee_number        AS feeNumber,
               p.full_name         AS patientName,
               sc.name             AS feePaymentMethod,
               COALESCE(f.fee_payment_total, 0) AS feePaymentTotal,
               COALESCE(f.fee_discount, 0)      AS feeDisCount,
               COALESCE(f.fee_refund, 0)       AS feeRefund,
               COALESCE(f.fee_payment, 0)      AS feePayment,
               COALESCE(f.fee_ins_payment, 0)  AS feeInsPayment,
               discount.name       AS discountReason,
               sc1.name            AS insuranceCompany,
               COALESCE(f.fee_paymentvat, 0)    AS feePaymentVAT,
               f.description       AS description,
               se1.full_name       AS feeEmp,
               se2.full_name       AS feePaymentEmp
        
        FROM hms.fee f
                 LEFT JOIN hms.register r ON f.register_id = r.id
                 LEFT JOIN hms.patient p ON f.pid = p.id
                 LEFT JOIN system.sys_category sc ON f.fee_payment_method_id = sc.id
                 LEFT JOIN hms.fee_discount fd ON f.fee_discount_id = fd.id
                 LEFT JOIN system.sys_category discount ON fd.discount_reason = discount.id
                 LEFT JOIN system.sys_employee se1 ON f.fee_emp = se1.id
                 LEFT JOIN system.sys_employee se2 ON f.fee_payment_emp = se2.id
                 LEFT JOIN system.sys_category sc1 ON r.ins_id = sc1.id
        
        WHERE (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
	    AND (
            -- null
            CAST(:#{#search.feePaymentEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                    WHERE se.id = f.fee_payment_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentEmp} AS text) <> 'all'
                AND f.fee_payment_emp =
                    CAST(CAST(:#{#search.feePaymentEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feeEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feeEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                      WHERE se.id = f.fee_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feeEmp} AS text) <> 'all'
                AND f.fee_emp =
                    CAST(CAST(:#{#search.feeEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feePaymentMethod} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentMethod} AS text) = 'all'
                AND EXISTS (
                        SELECT 1
                        FROM system.sys_category sc
                        JOIN system.sys_group_category sgc 
                            ON sgc.id = sc.group_id
                        WHERE sc.id = f.fee_payment_method_id
                          AND sgc.code = 'PAYMENT_METHOD'
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentMethod} AS text) <> 'all'
                AND f.fee_payment_method_id =
                    CAST(CAST(:#{#search.feePaymentMethod} AS text) AS uuid)
            )
        )
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.feeNumber},null) is null or f.fee_number  ILIKE CONCAT('%', lower(:#{#search.feeNumber}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
        ORDER BY f.fee_time
    """,
    countQuery = """
        SELECT COUNT(*)
        FROM hms.fee f
         LEFT JOIN hms.register r ON f.register_id = r.id
         LEFT JOIN hms.patient p ON f.pid = p.id
        WHERE (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
          AND (
            -- null
            CAST(:#{#search.feePaymentEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                    WHERE se.id = f.fee_payment_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentEmp} AS text) <> 'all'
                AND f.fee_payment_emp =
                    CAST(CAST(:#{#search.feePaymentEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feeEmp} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feeEmp} AS text) = 'all'
                AND EXISTS (
                    SELECT 1
                    FROM system.sys_employee se
                      WHERE se.id = f.fee_emp
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feeEmp} AS text) <> 'all'
                AND f.fee_emp =
                    CAST(CAST(:#{#search.feeEmp} AS text) AS uuid)
            )
        )
        
        AND (
            -- null
            CAST(:#{#search.feePaymentMethod} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.feePaymentMethod} AS text) = 'all'
                AND EXISTS (
                        SELECT 1
                        FROM system.sys_category sc
                        JOIN system.sys_group_category sgc 
                            ON sgc.id = sc.group_id
                        WHERE sc.id = f.fee_payment_method_id
                          AND sgc.code = 'PAYMENT_METHOD'
                )
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.feePaymentMethod} AS text) <> 'all'
                AND f.fee_payment_method_id =
                    CAST(CAST(:#{#search.feePaymentMethod} AS text) AS uuid)
            )
        )
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.feeNumber},null) is null or f.fee_number  ILIKE CONCAT('%', lower(:#{#search.feeNumber}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
    """,
        nativeQuery = true
    )
    fun searchReceiptDetails(
        search: SearchReceiptDetailsRequest,
        pageable: Pageable,
    ): Page<BC012ChiTietPhieuThuRes>

    @Query(
        """
            SELECT f.fee_time AS feeDate,
               r.code                            AS registerCode,
               p.code                            AS patientCode,
               p.full_name                       AS patientName,
               f.fee_number                      AS feeNumber,
               sg.name                           AS serviceGroupName,
               ss.name                           as serviceName,
                COALESCE(fd.quantity, 0)                      AS quantity,
                COALESCE(fd.fee_price_base, 0)                 AS feePriceBase,
                COALESCE(rs.additional_fee, 0)                 AS surcharge, -- phu thu
                COALESCE(fd.fee_insurance_amount, 0)           AS insuranceAmount,
                COALESCE(fd.fee_total_revenue, 0)              AS feeTotalRevenue,
                COALESCE(fd.fee_total_amount, 0)               AS feeTotalAmount,
                COALESCE(fd.fee_discount, 0)                   AS feeDiscount,
               0                                 AS deduction, -- chiết khấu
               CASE
                   WHEN fd.fee_total_revenue = 0 THEN 0
                   ELSE fd.fee_discount * 100 / fd.fee_total_revenue
                   END                           AS reductionRate,
               discount.name                     AS discountReason,
               hfd.discount_ref_no               AS discountRefNo,
               CASE
                    WHEN payment_method.code = '01'
                    THEN COALESCE(fd.fee_total_paid, 0)
                    ELSE 0
                END AS cashAmount,
                
                CASE
                    WHEN payment_method.code = '02'
                    THEN COALESCE(fd.fee_total_paid, 0)
                    ELSE 0
                END AS transferAmount,
                
                CASE
                    WHEN payment_method.code = '03'
                    THEN COALESCE(fd.fee_total_paid, 0)
                    ELSE 0
                END AS walletAmount,
                
                CASE
                    WHEN payment_method.code NOT IN ('01', '02', '03')
                    THEN COALESCE(fd.fee_total_paid, 0)
                    ELSE 0
                END AS otherAmount,
                COALESCE(fd.fee_outstanding_amount, 0)         AS feeOutstandingAmount,
               payment_method.name               AS feePaymentMethod,
               COALESCE(fd.fee_total_paid, 0)                AS feeTotalPaid,
               (SELECT si.name FROM system.sys_insurance si WHERE r.is_insurance = TRUE AND f.is_insurance = TRUE AND r.ins_id = si.id) AS insuranceName,
               (SELECT hr.code
                FROM hms.register hr
                WHERE hr.patient_id = p.id
                ORDER BY hr.register_date
                LIMIT 1)                         AS registerCodeFirst,
               resource_visit.name               AS resourceVisit,
               sf.name                           AS resourceUser,
               spec.name                         AS specName,
               sale.name                         AS saleName,
               user_order.full_name              AS userOrder,
               user_service.full_name            AS userService,
               user_additional.full_name         AS userAdditional,
               scc.contract_number               AS contractNumber,
               combo.name                        AS comboName,
               f.description                     AS description
        
        FROM hms.fee_detail fd
                 LEFT JOIN hms.register_service rs ON fd.fee_item_id = rs.id
                 LEFT JOIN hms.fee f ON fd.fee_id = f.id
                 LEFT JOIN hms.register r ON f.register_id = r.id
                 LEFT JOIN hms.register_order ro ON fd.register_order_number = ro.register_order_number
                 LEFT JOIN hms.patient p ON f.pid = p.id
                 LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
                 LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
                 LEFT JOIN system.sys_category payment_method ON f.fee_payment_method_id = payment_method.id
                 LEFT JOIN hms.fee_discount hfd ON f.fee_discount_id = hfd.id
                 LEFT JOIN system.sys_category discount ON hfd.discount_reason = discount.id
                 LEFT JOIN system.sys_category resource_visit ON r.resource_visit = resource_visit.id
                 LEFT JOIN system.sys_employee user_order ON rs.user_order = user_order.id
                 LEFT JOIN system.sys_employee user_service ON rs.user_service = user_service.id
                 LEFT JOIN system.sys_employee user_additional ON ro.user_additional = user_additional.id
                 LEFT JOIN system.sys_employee_partner_org epo ON r.resource_user = epo.partner_id
                 LEFT JOIN system.sys_facility sf ON epo.org_id = sf.id
                 LEFT JOIN system.sys_category spec ON epo.spec_id = spec.id
                 LEFT JOIN system.sys_employee_partner_sale eps ON r.resource_user = eps.partner_id
                 LEFT JOIN system.sys_employee sale ON eps.employee_id = sale.id
                 LEFT JOIN hms.service_combo_customer scc ON fd.combo_id = scc.id
                 LEFT JOIN system.sys_service_combo combo ON scc.combo_id = combo.id
        WHERE rs.fee_status = cast(:#{#feeStatus.name} as hms.fee_status )
          
          AND (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
          AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
          AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
          
          AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
          AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
          
          AND (
            -- null
            CAST(:#{#search.serviceGroupName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceGroupName} AS text) = 'all'
                 AND sg.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceGroupName} AS text) <> 'all'
                AND rs.service_group_id =
                    CAST(CAST(:#{#search.serviceGroupName} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.serviceName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceName} AS text) = 'all'
                 AND ss.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceName} AS text) <> 'all'
                AND rs.service_id =
                    CAST(CAST(:#{#search.serviceName} AS text) AS uuid)
            )
          )
          
           AND (
            -- null
            CAST(:#{#search.resourceVisit} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.resourceVisit} AS text) = 'all'
                 AND resource_visit.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.resourceVisit} AS text) <> 'all'
                AND r.resource_visit =
                    CAST(CAST(:#{#search.resourceVisit} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userOrder} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userOrder} AS text) = 'all'
                 AND user_order.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userOrder} AS text) <> 'all'
                AND rs.user_order =
                    CAST(CAST(:#{#search.userOrder} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userAdditional} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userAdditional} AS text) = 'all'
                 AND user_additional.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userAdditional} AS text) <> 'all'
                AND ro.user_additional =
                    CAST(CAST(:#{#search.userAdditional} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userService} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userService} AS text) = 'all'
                 AND user_service.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userService} AS text) <> 'all'
                AND rs.user_service =
                    CAST(CAST(:#{#search.userService} AS text) AS uuid)
            )
          )
          
        ORDER BY r.register_date
    """,
    countQuery = """
       SELECT COUNT(*)
        FROM (
            SELECT fd.id
            FROM hms.fee_detail fd
                     LEFT JOIN hms.register_service rs ON fd.fee_item_id = rs.id
                     LEFT JOIN hms.fee f ON fd.fee_id = f.id
                     LEFT JOIN hms.register r ON f.register_id = r.id
                     LEFT JOIN hms.register_order ro ON fd.register_order_number = ro.register_order_number
                     LEFT JOIN hms.patient p ON f.pid = p.id
                     LEFT JOIN system.sys_service ss ON rs.service_id = ss.id
                     LEFT JOIN system.sys_service_group sg ON rs.service_group_id = sg.id
                     LEFT JOIN system.sys_category payment_method ON f.fee_payment_method_id = payment_method.id
                     LEFT JOIN hms.fee_discount hfd ON f.fee_discount_id = hfd.id
                     LEFT JOIN system.sys_category discount ON hfd.discount_reason = discount.id
                     LEFT JOIN system.sys_category resource_visit ON r.resource_visit = resource_visit.id
                     LEFT JOIN system.sys_employee user_order ON rs.user_order = user_order.id
                     LEFT JOIN system.sys_employee user_service ON rs.user_service = user_service.id
                     LEFT JOIN system.sys_employee user_additional ON ro.user_additional = user_additional.id
                     LEFT JOIN system.sys_employee_partner_org epo ON r.resource_user = epo.partner_id
                     LEFT JOIN system.sys_facility sf ON epo.org_id = sf.id
                     LEFT JOIN system.sys_category spec ON epo.spec_id = spec.id
                     LEFT JOIN system.sys_employee_partner_sale eps ON r.resource_user = eps.partner_id
                     LEFT JOIN system.sys_employee sale ON eps.employee_id = sale.id
                     LEFT JOIN hms.service_combo_customer scc ON fd.combo_id = scc.id
                     LEFT JOIN system.sys_service_combo combo ON scc.combo_id = combo.id
            WHERE rs.fee_status = CAST(:#{#feeStatus.name} AS hms.fee_status)
            
              AND (coalesce(:#{#search.siteId},null) is null or f.site_id = :#{#search.siteId})
              AND (coalesce(:#{#search.fromDate},null) is null or f.fee_time >= :#{#search.fromDate})
              AND (coalesce(:#{#search.toDate},null) is null or f.fee_time <= :#{#search.toDate})
              
              AND (coalesce(:#{#search.registerCode},null) is null or r.code  ILIKE CONCAT('%', lower(:#{#search.registerCode}), '%'))
              AND (coalesce(:#{#search.patientName},null) is null or p.full_name  ILIKE CONCAT('%', lower(:#{#search.patientName}), '%'))
              
          AND (
            -- null
            CAST(:#{#search.serviceGroupName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceGroupName} AS text) = 'all'
                 AND sg.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceGroupName} AS text) <> 'all'
                AND rs.service_group_id =
                    CAST(CAST(:#{#search.serviceGroupName} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.serviceName} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.serviceName} AS text) = 'all'
                 AND ss.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.serviceName} AS text) <> 'all'
                AND rs.service_id =
                    CAST(CAST(:#{#search.serviceName} AS text) AS uuid)
            )
          )
          
           AND (
            -- null
            CAST(:#{#search.resourceVisit} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.resourceVisit} AS text) = 'all'
                 AND resource_visit.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.resourceVisit} AS text) <> 'all'
                AND r.resource_visit =
                    CAST(CAST(:#{#search.resourceVisit} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userOrder} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userOrder} AS text) = 'all'
                 AND user_order.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userOrder} AS text) <> 'all'
                AND rs.user_order =
                    CAST(CAST(:#{#search.userOrder} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userAdditional} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userAdditional} AS text) = 'all'
                 AND user_additional.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userAdditional} AS text) <> 'all'
                AND ro.user_additional =
                    CAST(CAST(:#{#search.userAdditional} AS text) AS uuid)
            )
          )
          
          AND (
            -- null
            CAST(:#{#search.userService} AS text) IS NULL
        
            OR
        
            -- = 'all'
            (
                CAST(:#{#search.userService} AS text) = 'all'
                 AND user_service.id IS NOT NULL
            )
        
            OR
        
            -- = uuid
            (
                CAST(:#{#search.userService} AS text) <> 'all'
                AND rs.user_service =
                    CAST(CAST(:#{#search.userService} AS text) AS uuid)
            )
          )
    ) t
    """,
        nativeQuery = true
    )
    fun searchServiceRevenueDetails(
        search: SearchServiceRevenueDetailsRequest,
        pageable: Pageable,
        feeStatus: FeeStatus = FeeStatus.PAID,
    ): Page<BCDoanhThuDVChiTietRes>

    @Query(
        value = """
       SELECT v.code                                    AS voucherCode,
       v.name                                    AS voucherName,
       pp.name                                   AS promotionProgramName,
       TO_CHAR(pp.effective_date, 'DD/MM/YYYY')  AS effectiveDate,
       TO_CHAR(pp.expire_date, 'DD/MM/YYYY')     AS expireDate,
       sc.name                                   AS applicableObject,
       pp.description                            AS description,
       vp.quantity                               AS quantity,
       COALESCE(vs_stats.used_count, 0)          AS quantityCustomer,
       vp.quantity - COALESCE(vs_stats.used_count, 0) AS inventoryQuantity
FROM hms.voucher v
         INNER JOIN hms.promotion_voucher pv ON v.id = pv.voucher_id
         INNER JOIN hms.promotion_program pp ON pp.id = pv.program_id
         LEFT JOIN system.sys_category sc ON pp.type_id = sc.id
         LEFT JOIN hms.voucher_publish vp ON v.id = vp.voucher_id
         LEFT JOIN (
             SELECT voucher_id, 
                    COUNT(*) AS used_count
             FROM hms.voucher_serial
             WHERE used = TRUE
             GROUP BY voucher_id
         ) vs_stats ON vs_stats.voucher_id = v.id
WHERE v.is_active = TRUE
  AND v.is_deleted = FALSE
  AND pp.is_deleted = FALSE
  AND pp.is_active = TRUE
        """, nativeQuery = true
    )
    fun searchDataExportReportVoucherAggregate(pageable: Pageable): Page<ReportVoucherAggregateDataModel>

    @Query(
        value = """
        SELECT r.code          AS registerCode,
       p.code          AS patientCode,
       p.full_name     AS patientName,
       p.phone_number  AS phoneNumber,
       gender.name     AS gender,
       p.year_of_birth AS yearOfBirth,
       r.age           AS age,
       p.full_address  AS fullAddress,
       vh.payment      AS totalVoucherAmount,
       vs.serial       AS voucherSerial

FROM hms.register r
         LEFT JOIN hms.patient p ON r.patient_id = p.id
         LEFT JOIN system.sys_category gender ON p.gender = gender.id
         INNER JOIN hms.voucher_history vh ON r.id = vh.register_id
         JOIN hms.voucher_serial vs ON vh.id = vs.voucher_id
WHERE r.is_deleted = FALSE
  AND r.is_active = TRUE
  AND p.is_deleted = FALSE
  AND p.is_active = TRUE
ORDER BY r.created_at DESC
        """, nativeQuery = true
    )
    fun searchDataReportVoucherDetail(pageable: Pageable): Page<ReportVoucherDetailDataModel>
}