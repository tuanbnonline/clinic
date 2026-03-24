package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.SearchMedicalHistoryFeeRequest

@Repository
class FeeRepositoryCustomImpl: FeeRepositoryCustom {

    override fun buildExportSqlFeeComplete(
        searchModel: RegisterCompletePaymentSearchModel?,
        feeType: FeeType?,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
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
               se.full_name         AS feeEmp,
               hf.register_id       AS registerId,
               hf.service_combo_customer_id AS serviceComboCustomerId,
               hf.isvat             AS vat
        FROM hms.fee hf
             LEFT JOIN hms.register hr
                 ON hf.register_id = hr.id
                 AND hr.is_active = TRUE
                 AND hr.is_deleted = FALSE
             LEFT JOIN hms.patient hp
                 ON hf.pid = hp.id
             LEFT JOIN system.sys_category gender
                 ON hp.gender = gender.id
                 AND gender.is_deleted = FALSE
                 AND gender.is_active = TRUE
             LEFT JOIN system.sys_employee se
                 ON hf.fee_emp = se.id
        WHERE hf.is_active = TRUE
          AND hf.is_deleted = FALSE
          AND hp.is_deleted = FALSE
          AND hf.is_cancel = FALSE
        """.trimIndent()
        )

        // ================= FILTER =================

        if (searchModel != null) {
            if (!searchModel.vnInsNum.isNullOrBlank()) {
                sql.append(" AND hr.vn_ins_num ILIKE ? ")
                params.add("%${searchModel.vnInsNum.trim().lowercase()}%")
            }
        }

        if (searchModel != null) {
            if (searchModel.gender != null) {
                sql.append(" AND hp.gender = ? ")
                params.add(searchModel.gender)
            }
        }

        if (searchModel != null) {
            if (!searchModel.registerCode.isNullOrBlank()) {
                sql.append(" AND hr.code ILIKE ? ")
                params.add("%${searchModel.registerCode.trim().lowercase()}%")
            }
        }

        if (searchModel != null) {
            if (!searchModel.customerName.isNullOrBlank()) {
                sql.append(" AND hp.full_name ILIKE ? ")
                params.add("%${searchModel.customerName.trim().lowercase()}%")
            }
        }

        if (searchModel != null) {
            if (searchModel.requestType != null) {
                sql.append(" AND hr.request_type = ? ")
                params.add(searchModel.requestType)
            }
        }

        if (searchModel != null) {
            if (searchModel.feeEmp != null) {
                sql.append(" AND hf.fee_emp = ? ")
                params.add(searchModel.feeEmp)
            }
        }

        if (searchModel != null) {
            if (searchModel.fromDateOfBirth != null) {
                sql.append(" AND hp.date_of_birth >= ? ")
                params.add(searchModel.fromDateOfBirth)
            }
        }

        if (searchModel != null) {
            if (searchModel.toDateOfBirth != null) {
                sql.append(" AND hp.date_of_birth <= ? ")
                params.add(searchModel.toDateOfBirth)
            }
        }

        if (searchModel != null) {
            if (searchModel.paymentFromDate != null) {
                sql.append(" AND hf.fee_date >= ? ")
                params.add(searchModel.paymentFromDate)
            }
        }

        if (searchModel != null) {
            if (searchModel.paymentToDate != null) {
                sql.append(" AND hf.fee_date <= ? ")
                params.add(searchModel.paymentToDate)
            }
        }

//        if (feeType != null) {
//            sql.append(" AND hf.fee_type = CAST(? AS hms.fee_type) ")
//            params.add(feeType.name)
//        }

        sql.append(" ORDER BY hf.fee_time DESC ")
        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }

    override fun buildExportSqlMedicalHistoryLookupFee(
        searchModel: SearchMedicalHistoryFeeRequest,
        params: MutableList<Any>
    ): String {
        val sql = StringBuilder()

        sql.append("""
        SELECT hrs.id                     AS serviceId,
               ss.name                    AS serviceName,
               sc.name                    AS priceType,
               hrs.is_combo               AS combo,
               hrs.price                  AS price,
               hrs.quantity               AS quantity,
               ((hrs.price + COALESCE(hrs.additional_fee, 0)) * hrs.quantity - COALESCE(fdd.discount, 0)) AS intoMoney,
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
               f.id                       AS feeId,
               fc.cancel_no               AS cancelNo,
               si.insurance_amount        AS insuranceAmount,
               fdd.discount               AS discount,
               f.fee_date                 AS feeDate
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
        WHERE 1=1
    """)

        if (searchModel.registerId != null) {
            sql.append(" AND hrs.register_id = ? ")
            sql.append(" AND hr.id = ? ")
            params.add(searchModel.registerId)
            params.add(searchModel.registerId)
        }

        if (!searchModel.keyword.isNullOrBlank() && searchModel.keyword != "null") {
            sql.append(
                """
            AND unaccent(f.fee_number) ILIKE unaccent(?)
            """.trimIndent()
            )
            params.add("%${searchModel.keyword!!.trim()}%")
        }

        sql.append("""
        AND hp.is_deleted = FALSE
        AND hp.is_active = TRUE
        AND hrs.is_active = TRUE
        AND hrs.is_deleted = FALSE
        AND hr.is_deleted = FALSE
        AND hr.is_active = TRUE
    """.trimIndent())

        sql.append(" ORDER BY f.fee_date DESC ")

        return sql.toString()
    }

}