package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel

@Repository
class FeeCashOtherRepositoryCustomImpl: FeeCashOtherRepositoryCustom {

    override fun buildExportSqlFeeIncome(
        searchModel: FeeCashOtherSearchModel?,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
        SELECT fo.id         AS id,
               fo.code       AS code,
               fo.payer_name AS payerName,
               fo.note       AS note,
               fo.total      AS total,
               fo.reason_id  AS reasonId,
               fo.type       AS type,
               fo.fee_method AS feeMethod,
               se.full_name  AS employee,
               fo.date       AS date,
               reason_category.name AS reasonName
        FROM hms.fee_cash_other fo
             LEFT JOIN system.sys_employee se
                 ON fo.employee = se.id
             LEFT JOIN system.sys_category reason_category
                 ON reason_category.id = fo.reason_id
        WHERE fo.is_active = TRUE
          AND fo.is_deleted = FALSE
        """.trimIndent()
        )

        if (searchModel != null) {
            if (!searchModel.code.isNullOrBlank()) {
                sql.append(" AND fo.code ILIKE ? ")
                params.add("%${searchModel.code.trim().lowercase()}%")
            }
        }

        if (searchModel != null) {
            if (!searchModel.employee.isNullOrBlank()) {
                sql.append(" AND se.full_name ILIKE ? ")
                params.add("%${searchModel.employee.trim().lowercase()}%")
            }
        }

        if (searchModel != null) {
            if (searchModel.dateFrom != null) {
                sql.append(" AND fo.date >= ? ")
                params.add(searchModel.dateFrom)
            }
        }

        if (searchModel != null) {
            if (searchModel.dateTo != null) {
                sql.append(" AND fo.date <= ? ")
                params.add(searchModel.dateTo)
            }
        }

        sql.append(" ORDER BY fo.date DESC ")
        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }

}