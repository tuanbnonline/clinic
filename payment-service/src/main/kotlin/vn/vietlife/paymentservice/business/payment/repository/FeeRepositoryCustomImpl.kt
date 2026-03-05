package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel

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

}