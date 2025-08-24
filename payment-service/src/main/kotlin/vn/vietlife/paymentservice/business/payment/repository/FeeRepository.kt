package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.TransactionHistorySearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeDetailExportResInterface
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponse
import vn.vietlife.paymentservice.business.payment.dto.response.FeeResponseSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentDetailHistoriesProject
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentGeneralExportDataInterface
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterCompletePaymentSearchDataModel
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.entity.Fee
import java.util.*

@Repository
interface FeeRepository : JpaRepository<Fee, UUID> {

    @Query(
        """
    WITH discount_total AS (
        SELECT fdd.discount_item AS register_service_id,
               SUM(fdd.discount) AS total_discount,
               fdd.id            AS discount_detail_id
        FROM hms.fee_discount fd
                 JOIN hms.fee_discount_detail fdd ON fd.id = fdd.discount_id
        GROUP BY fdd.discount_item, fdd.id
    ),
    fee_advance_total AS (
        SELECT register_id,
               SUM(fee_advance) AS total_fee_advance
        FROM hms.fee_advance
        WHERE fee_advance_status IS NULL OR fee_advance_status = FALSE
        GROUP BY register_id
    )

    SELECT hrs.id                                                      AS serviceId,
           ss.name                                                     AS serviceName,
           sc.name                                                     AS priceType,
           hrs.is_combo                                                AS isCombo,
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
           hr.register_type                                            AS registerType,
           COALESCE(fat.total_fee_advance, 0)                          AS feeAdvance,
           dt.discount_detail_id                                       AS discountDetailId,
           hrs.combo_id                                                AS comboId,
           hrs.service_id                                              AS sId

    FROM hms.register_service hrs
             JOIN hms.register hr ON hrs.register_id = hr.id
             JOIN hms.patient hp ON hrs.patient_id = hp.id
             LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
             LEFT JOIN system.sys_category sc ON hrs.type_price_id = sc.id
             LEFT JOIN discount_total dt ON hrs.id = dt.register_service_id
             LEFT JOIN fee_advance_total fat ON hr.id = fat.register_id 
    WHERE hr.id = CAST(:registerId AS uuid)
      AND hp.is_deleted = FALSE
      AND hp.is_active = TRUE
      AND (hrs.is_combo IS NULL OR hrs.is_combo = FALSE)
      AND hrs.is_active = TRUE
      AND hrs.is_deleted = FALSE
      AND hr.is_deleted = FALSE
      AND hr.is_active = TRUE
      AND (
        :statusPayment = TRUE OR (hrs.fee_status IS NULL OR hrs.fee_status = 0)
      )
      AND (hrs.status IS NULL OR hrs.status = 0 OR hrs.status = 1)
    """,
        nativeQuery = true
    )
    fun getLstRSForPayment(
        registerId: UUID,
        statusPayment: Boolean,
        pageable: Pageable
    ): Page<RegisterServiceResponse>

    @Query(
        """
SELECT hf.id          AS feeId,
       hf.fee_number AS feeNumber
FROM hms.fee hf
WHERE hf.is_deleted = FALSE
  AND hf.is_active = TRUE
  AND hf.is_cancel is NULL OR hf.is_cancel = FALSE
  AND hf.register_id = :registerId
    """, nativeQuery = true
    )
    fun findByRegisterId(registerId: UUID): List<FeeResponse>

//    @Query(
//        value = """
//        SELECT
//            t.customerCode,
//            t.registerCode,
//            t.customerName,
//            t.yearOfBirth,
//            t.transactionDate,
//            t.transactionType,
//            t.amount,
//            t.profileCode,
//            t.employeeName,
//            t.source_table
//        FROM (
//            -- BẮT ĐẦU CÁC UNION ALL Ở ĐÂY
//            SELECT hp.code AS customerCode,
//                   hr.code AS registerCode,
//                   hp.full_name AS customerName,
//                   hp.year_of_birth AS yearOfBirth,
//                   f.fee_date AS transactionDate,
//                   CASE
//                       WHEN f.fee_type = 0 THEN 'Thu dịch vụ chỉ định'
//                       WHEN f.fee_type = 1 THEN 'Tạm ứng'
//                       WHEN f.fee_type = 2 THEN 'Hoàn trả'
//                       WHEN f.fee_type = 3 THEN 'Thu gói'
//                       WHEN f.fee_type = 4 THEN 'Thu thuốc'
//                       ELSE 'Không xác định'
//                   END AS transactionType,
//                   f.fee_payment_total AS amount,
//                   f.fee_number AS profileCode,
//                   se.full_name AS employeeName,
//                   'fee' AS source_table
//            FROM hms.fee f
//                     LEFT JOIN hms.register hr ON f.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
//                     LEFT JOIN hms.patient hp ON f.pid = hp.id AND hp.is_deleted = FALSE
//                     LEFT JOIN system.sys_employee se ON f.fee_emp = se.id
//            WHERE f.is_active = TRUE AND f.is_deleted = FALSE
//
//            UNION ALL
//
//            SELECT hp.code, hr.code, hp.full_name, hp.year_of_birth,
//                   fa.fee_advance_time, 'Tạm ứng',
//                   fa.fee_advance, fa.advance_no, se.full_name, 'fee_advance'
//            FROM hms.fee_advance fa
//                     LEFT JOIN hms.register hr ON fa.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
//                     LEFT JOIN hms.patient hp ON fa.patient_id = hp.id AND hp.is_deleted = FALSE
//                     LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
//            WHERE fa.is_active = TRUE AND fa.is_deleted = FALSE
//
//            UNION ALL
//
//            SELECT hp.code, hr.code, hp.full_name, hp.year_of_birth,
//                   fr.fee_return_time, sc.name,
//                   fr.fee_return, fr.return_no, se.full_name, 'fee_return'
//            FROM hms.fee_return fr
//                     LEFT JOIN hms.register hr ON fr.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
//                     LEFT JOIN hms.patient hp ON fr.patient_id = hp.id AND hp.is_deleted = FALSE
//                     LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
//                     LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
//            WHERE fr.is_active = TRUE AND fr.is_deleted = FALSE
//
//            UNION ALL
//
//            SELECT CASE WHEN fe.type = 0 THEN hp.code ELSE NULL END,
//                   NULL,
//                   CASE WHEN fe.type = 0 THEN hp.full_name ELSE NULL END,
//                   CASE WHEN fe.type = 0 THEN hp.year_of_birth ELSE NULL END,
//                   fe.date,
//                   CASE
//                       WHEN fe.type = 0 THEN 'Chi cho bệnh nhân'
//                       WHEN fe.type = 1 THEN 'Chi nội bộ'
//                       WHEN fe.type = 2 THEN 'Chi khác'
//                       ELSE 'Không xác định'
//                   END,
//                   fe.total, fe.code, se.full_name, 'fee_expense'
//            FROM hms.fee_expense fe
//                     LEFT JOIN hms.patient hp ON fe.type = 0 AND fe.received_id = hp.id AND hp.is_deleted = FALSE
//                     LEFT JOIN system.sys_employee se ON fe.employee = se.id
//            WHERE fe.is_active = TRUE AND fe.is_deleted = FALSE
//
//            UNION ALL
//
//            SELECT CASE WHEN fc.type = 0 THEN hp.code ELSE NULL END,
//                   NULL,
//                   CASE WHEN fc.type = 0 THEN hp.full_name ELSE NULL END,
//                   CASE WHEN fc.type = 0 THEN hp.year_of_birth ELSE NULL END,
//                   fc.date,
//                   CASE
//                       WHEN fc.type = 0 THEN 'Thu từ bệnh nhân'
//                       WHEN fc.type = 1 THEN 'Thu từ nội bộ'
//                       WHEN fc.type = 2 THEN 'Thu khác'
//                       ELSE 'Không xác định'
//                   END,
//                   fc.total, fc.code, se.full_name, 'fee_cash_other'
//            FROM hms.fee_cash_other fc
//                     LEFT JOIN hms.patient hp ON fc.type = 0 AND fc.payer_id = hp.id AND hp.is_deleted = FALSE
//                     LEFT JOIN system.sys_employee se ON fc.employee = se.id
//            WHERE fc.is_active = TRUE AND fc.is_deleted = FALSE
//        ) AS t
//        WHERE 1=1
//            AND
//                (coalesce(:#{#searchModel.customerCode}, null) is null or lower(t.customerCode) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
//            AND
//                (coalesce(:#{#searchModel.registerCode}, null) is null or lower(t.registerCode) like concat('%',lower(:#{#searchModel.registerCode}),'%'))
//            AND
//                (coalesce(:#{#searchModel.customerName}, null) is null or lower(t.customerName) like concat('%',lower(:#{#searchModel.customerName}),'%'));
//        """,
//        nativeQuery = true
//    )
//    fun search(searchModel: TransactionHistorySearchModel?, pageable: Pageable): Page<FeeResponseSearchDataModel>

    @Query(
        value = """
            SELECT 
                t.customerCode,
                t.registerCode,
                t.customerName,
                t.yearOfBirth,
                t.transactionDate,
                t.transactionType,
                t.amount,
                t.profileCode,
                t.employeeName,
                t.source_table
            FROM (
                -- fee
                SELECT 
                    hp.code             AS customerCode,
                    hr.code             AS registerCode,
                    hp.full_name        AS customerName,
                    hp.year_of_birth    AS yearOfBirth,
                    f.fee_date          AS transactionDate,
                    CASE
                        WHEN f.fee_type = 0 THEN 'Thu dịch vụ chỉ định'
                        WHEN f.fee_type = 1 THEN 'Tạm ứng'
                        WHEN f.fee_type = 2 THEN 'Hoàn trả'
                        WHEN f.fee_type = 3 THEN 'Thu gói'
                        WHEN f.fee_type = 4 THEN 'Thu thuốc'
                        ELSE 'Không xác định'
                    END                 AS transactionType,
                    f.fee_payment_total AS amount,
                    f.fee_number        AS profileCode,
                    se.full_name        AS employeeName,
                    'fee'           AS source_table
                FROM hms.fee f
                LEFT JOIN hms.register hr ON f.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                LEFT JOIN hms.patient hp ON f.pid = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON f.fee_emp = se.id

                WHERE f.is_active = TRUE AND f.is_deleted = FALSE

                UNION ALL

                -- fee_advance
                SELECT 
                    hp.code, hr.code, hp.full_name, hp.year_of_birth,
                    fa.fee_advance_time,
                    'Tạm ứng',
                    fa.fee_advance,
                    fa.advance_no,
                    se.full_name,
                    'fee_advance'
                FROM hms.fee_advance fa
                LEFT JOIN hms.register hr ON fa.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                LEFT JOIN hms.patient hp ON fa.patient_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
                WHERE fa.is_active = TRUE AND fa.is_deleted = FALSE

                UNION ALL

                -- fee_return
                SELECT 
                    hp.code, hr.code, hp.full_name, hp.year_of_birth,
                    fr.fee_return_time,
                    sc.name,
                    fr.fee_return,
                    fr.return_no,
                    se.full_name,
                    'fee_return'
                FROM hms.fee_return fr
                LEFT JOIN hms.register hr ON fr.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                LEFT JOIN hms.patient hp ON fr.patient_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
                LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
                WHERE fr.is_active = TRUE AND fr.is_deleted = FALSE

                UNION ALL

                -- fee_expense
                SELECT 
                    CASE WHEN fe.type = 0 THEN hp.code ELSE NULL END,
                    NULL,
                    CASE WHEN fe.type = 0 THEN hp.full_name ELSE NULL END,
                    CASE WHEN fe.type = 0 THEN hp.year_of_birth ELSE NULL END,
                    fe.date,
                    CASE
                        WHEN fe.type = 0 THEN 'Chi cho bệnh nhân'
                        WHEN fe.type = 1 THEN 'Chi nội bộ'
                        WHEN fe.type = 2 THEN 'Chi khác'
                        ELSE 'Không xác định'
                    END,
                    fe.total,
                    fe.code,
                    se.full_name,
                    'fee_expense'
                FROM hms.fee_expense fe
                LEFT JOIN hms.patient hp ON fe.type = 0 AND fe.received_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fe.employee = se.id
                WHERE fe.is_active = TRUE AND fe.is_deleted = FALSE

                UNION ALL

                -- fee_cash_other
                SELECT 
                    CASE WHEN fc.type = 0 THEN hp.code ELSE NULL END,
                    NULL,
                    CASE WHEN fc.type = 0 THEN hp.full_name ELSE NULL END,
                    CASE WHEN fc.type = 0 THEN hp.year_of_birth ELSE NULL END,
                    fc.date,
                    CASE
                        WHEN fc.type = 0 THEN 'Thu từ bệnh nhân'
                        WHEN fc.type = 1 THEN 'Thu từ nội bộ'
                        WHEN fc.type = 2 THEN 'Thu khác'
                        ELSE 'Không xác định'
                    END,
                    fc.total,
                    fc.code,
                    se.full_name,
                    'fee_cash_other'
                FROM hms.fee_cash_other fc
                LEFT JOIN hms.patient hp ON fc.type = 0 AND fc.payer_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fc.employee = se.id
                WHERE fc.is_active = TRUE AND fc.is_deleted = FALSE
            ) t
            WHERE 1 = 1
            AND
                (coalesce(:#{#searchModel.customerCode}, null) is null or lower(t.customerCode) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.registerCode}, null) is null or lower(t.registerCode) like concat('%',lower(:#{#searchModel.registerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.customerName}, null) is null or lower(t.customerName) like concat('%',lower(:#{#searchModel.customerName}),'%'))
        """,
        countQuery = """
            SELECT COUNT(1)
            FROM (
                -- fee
                SELECT 
                    hp.code             AS customerCode,
                    hr.code             AS registerCode,
                    hp.full_name        AS customerName,
                    hp.year_of_birth    AS yearOfBirth,
                    f.fee_date          AS transactionDate,
                    CASE
                        WHEN f.fee_type = 0 THEN 'Thu dịch vụ chỉ định'
                        WHEN f.fee_type = 1 THEN 'Tạm ứng'
                        WHEN f.fee_type = 2 THEN 'Hoàn trả'
                        WHEN f.fee_type = 3 THEN 'Thu gói'
                        WHEN f.fee_type = 4 THEN 'Thu thuốc'
                        ELSE 'Không xác định'
                    END                 AS transactionType,
                    f.fee_payment_total AS amount,
                    f.fee_number        AS profileCode,
                    se.full_name        AS employeeName,
                    'fee'           AS source_table
                FROM hms.fee f
                LEFT JOIN hms.register hr ON f.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                LEFT JOIN hms.patient hp ON f.pid = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON f.fee_emp = se.id

                WHERE f.is_active = TRUE AND f.is_deleted = FALSE

                UNION ALL

                -- fee_advance
                SELECT 
                    hp.code, hr.code, hp.full_name, hp.year_of_birth,
                    fa.fee_advance_time,
                    'Tạm ứng',
                    fa.fee_advance,
                    fa.advance_no,
                    se.full_name,
                    'fee_advance'
                FROM hms.fee_advance fa
                LEFT JOIN hms.register hr ON fa.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                LEFT JOIN hms.patient hp ON fa.patient_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fa.employee_id = se.id
                WHERE fa.is_active = TRUE AND fa.is_deleted = FALSE

                UNION ALL

                -- fee_return
                SELECT 
                    hp.code, hr.code, hp.full_name, hp.year_of_birth,
                    fr.fee_return_time,
                    sc.name,
                    fr.fee_return,
                    fr.return_no,
                    se.full_name,
                    'fee_return'
                FROM hms.fee_return fr
                LEFT JOIN hms.register hr ON fr.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
                LEFT JOIN hms.patient hp ON fr.patient_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fr.employee_id = se.id
                LEFT JOIN system.sys_category sc ON fr.type_return = sc.id
                WHERE fr.is_active = TRUE AND fr.is_deleted = FALSE

                UNION ALL

                -- fee_expense
                SELECT 
                    CASE WHEN fe.type = 0 THEN hp.code ELSE NULL END,
                    NULL,
                    CASE WHEN fe.type = 0 THEN hp.full_name ELSE NULL END,
                    CASE WHEN fe.type = 0 THEN hp.year_of_birth ELSE NULL END,
                    fe.date,
                    CASE
                        WHEN fe.type = 0 THEN 'Chi cho bệnh nhân'
                        WHEN fe.type = 1 THEN 'Chi nội bộ'
                        WHEN fe.type = 2 THEN 'Chi khác'
                        ELSE 'Không xác định'
                    END,
                    fe.total,
                    fe.code,
                    se.full_name,
                    'fee_expense'
                FROM hms.fee_expense fe
                LEFT JOIN hms.patient hp ON fe.type = 0 AND fe.received_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fe.employee = se.id
                WHERE fe.is_active = TRUE AND fe.is_deleted = FALSE

                UNION ALL

                -- fee_cash_other
                SELECT 
                    CASE WHEN fc.type = 0 THEN hp.code ELSE NULL END,
                    NULL,
                    CASE WHEN fc.type = 0 THEN hp.full_name ELSE NULL END,
                    CASE WHEN fc.type = 0 THEN hp.year_of_birth ELSE NULL END,
                    fc.date,
                    CASE
                        WHEN fc.type = 0 THEN 'Thu từ bệnh nhân'
                        WHEN fc.type = 1 THEN 'Thu từ nội bộ'
                        WHEN fc.type = 2 THEN 'Thu khác'
                        ELSE 'Không xác định'
                    END,
                    fc.total,
                    fc.code,
                    se.full_name,
                    'fee_cash_other'
                FROM hms.fee_cash_other fc
                LEFT JOIN hms.patient hp ON fc.type = 0 AND fc.payer_id = hp.id AND hp.is_deleted = FALSE
                LEFT JOIN system.sys_employee se ON fc.employee = se.id
                WHERE fc.is_active = TRUE AND fc.is_deleted = FALSE
            ) t
            WHERE 1 = 1
                      AND
                (coalesce(:#{#searchModel.customerCode}, null) is null or lower(t.customerCode) like concat('%',lower(:#{#searchModel.customerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.registerCode}, null) is null or lower(t.registerCode) like concat('%',lower(:#{#searchModel.registerCode}),'%'))
            AND
                (coalesce(:#{#searchModel.customerName}, null) is null or lower(t.customerName) like concat('%',lower(:#{#searchModel.customerName}),'%'))
        """,
        nativeQuery = true
    )
    fun searchTransactionHistory(
        searchModel: TransactionHistorySearchModel?,
        pageable: Pageable
    ): Page<FeeResponseSearchDataModel>

    override fun findById(id: UUID): Optional<Fee>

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
       hf.fee_status        AS feeStatus,
       hf.fee_payment_emp   AS feePaymentEmp

FROM hms.fee hf
         LEFT JOIN hms.register hr
                   ON hf.fee_type = 0 AND hf.register_id = hr.id AND hr.is_active = TRUE AND hr.is_deleted = FALSE
         LEFT JOIN hms.patient hp ON hf.pid = hp.id

WHERE hf.is_active = TRUE
  AND hf.is_deleted = FALSE
  AND hp.is_deleted = FALSE
    AND (coalesce(:#{#searchModel.vnInsNum}, null) is null or
       lower(hr.vn_ins_num) like concat('%', lower(:#{#searchModel.vnInsNum}), '%'))
  AND (coalesce(:#{#searchModel.gender}, null) IS NULL OR hp.gender = :#{#searchModel.gender})
  AND (coalesce(:#{#searchModel.registerCode}, null) is null or
       lower(hr.code) like concat('%', lower(:#{#searchModel.registerCode}), '%'))
  AND (coalesce(:#{#searchModel.customerName}, null) is null or
       lower(hp.full_name) like concat('%', lower(:#{#searchModel.customerName}), '%'))
  AND (coalesce(:#{#searchModel.requestType}, null) IS NULL OR hr.request_type = :#{#searchModel.requestType})
AND (coalesce(:#{#searchModel.feeEmp}, null) IS NULL OR hf.fee_emp = :#{#searchModel.feeEmp})

ORDER BY hf.fee_time DESC
    """,
        nativeQuery = true
    )
    fun searchFeeComplete(
        searchModel: RegisterCompletePaymentSearchModel?,
        pageable: Pageable
    ): Page<RegisterCompletePaymentSearchDataModel>

    fun findByRegisterIdAndPid(registerId: UUID, pid: UUID): Optional<Fee>

    @Query(
        """
    SELECT DISTINCT scc.id                         AS serviceId,
                ss.name                        AS serviceName,
                'Combo'                        AS priceType,
                TRUE                           AS combo,
                spd.price_combo                AS price,
                scd.quantity                   AS quantity,
                -- intoMoney = price * quantity
                spd.price_combo * scd.quantity AS intoMoney,
                0                              AS discount,
                -- costAfter = price - discount
                spd.price_combo * scd.quantity AS costAfter,
                NULL                           AS status,
                scc.payment_status             AS feeStatus,
                NULL                           AS registerId,
                hp.id                          AS patientId,
                NULL                           AS registerCode,
                NULL                           AS registerType,
                NULL                           AS feeAdvance,
                scc.combo_id                   AS comboId
FROM hms.service_combo_customer_detail scd
         LEFT JOIN hms.service_combo_customer scc ON scd.service_combo_customer_id = scc.id
         LEFT JOIN hms.patient hp ON scc.customer_id = hp.id
         INNER JOIN system.sys_service_combo_detail spd
                    ON scd.service_id = spd.service_id AND scd.combo_id = spd.combo_id
         LEFT JOIN system.sys_service ss ON scd.service_id = ss.id
WHERE scc.customer_id = :patientId
  AND hp.is_deleted = FALSE
  AND hp.is_active = TRUE
  AND scc.is_active = TRUE
  AND scc.is_deleted = FALSE
  AND scc.active_time <= CURRENT_TIMESTAMP
  AND CURRENT_TIMESTAMP < scc.expire_time
    """, nativeQuery = true
    )
    fun getServiceComBoCustomerDetail(patientId: UUID, pageable: Pageable): Page<RegisterServiceResponse>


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
        select  fd.*,
                scc.name as feeItemName,
                f.id as feeId,
                f.fee_type as feeType,
                f.fee_number as feeNumber,
                f.fee_payment_date as feePaymentDate,
                f.fee_payment_time as feePaymentTime,
                f.fee_payment as feePayment,
                f.vat_number as vatNumber,
                s.name as siteName,
                e.full_name as empOrderName
        from hms.fee_detail fd 
            join hms.fee f on fd.fee_id = f.id and f.pid = :patientId
            left join system.sys_service_combo scc on fd.fee_item_id = scc.id
            left join system.sys_site s on fd.site_id =s.id and s.is_deleted = false and s.is_active = true
            left join system.sys_employee e on fd.emp_order_id = e.id and s.is_deleted = false and s.is_active = true
        where fd.is_active = true and fd.is_deleted = false
    """, nativeQuery = true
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
FROM hms.hms_fee f
         LEFT JOIN hms.his_patient hp ON f.pid = hp.id
         LEFT JOIN hms.his_register hr ON f.register_id = hr.id
         LEFT JOIN system.sys_site ss ON f.site_id = ss.id
WHERE f.pid = :patientId
  AND f.site_id = :siteId
  AND f.register_id = :registerId
    """, nativeQuery = true
    )
    fun getDataPaymentGeneralExport(
        patientId: UUID,
        registerId: UUID?,
        siteId: UUID?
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
FROM hms.his_register_service hrs
         LEFT JOIN system.sys_service_group sg ON hrs.service_group_id = sg.id
         LEFT JOIN system.sys_service ss ON hrs.service_id = ss.id
WHERE hrs.fee_id = :feeId
    """, nativeQuery = true
    )
    fun getServicePaid(feeId: UUID?): List<FeeDetailExportResInterface>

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
FROM hms.hms_fee f
         LEFT JOIN hms.his_patient hp ON f.pid = hp.id
         LEFT JOIN hms.his_register hr ON f.register_id = hr.id
         LEFT JOIN system.sys_site ss ON f.site_id = ss.id
WHERE f.id = :feeId
    """, nativeQuery = true
    )
    fun getDataExportTransactionHistory(
        feeId: UUID?
    ): PaymentGeneralExportDataInterface

}