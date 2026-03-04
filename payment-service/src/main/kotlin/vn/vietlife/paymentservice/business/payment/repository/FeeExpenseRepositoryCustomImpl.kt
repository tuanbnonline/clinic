package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel

@Repository
class FeeExpenseRepositoryCustomImpl: FeeExpenseRepositoryCustom {

    override fun buildExportSqlFeeExpense(
        searchModel: FeeExpenseSearchModel?,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
        SELECT fe.id        AS id,
               fe.code          AS code,
               fe.received_name AS receivedName,
               fe.note          AS note,
               fe.total         AS total,
               fe.reason_id     AS reasonId,
               fe.type          AS type,
               se.full_name     AS employee,
               fe.date          AS date,
               reason_category.name AS reasonName
        FROM hms.fee_expense fe
             LEFT JOIN system.sys_employee se
                 ON fe.employee = se.id
             LEFT JOIN system.sys_category reason_category
                 ON reason_category.id = fe.reason_id
        WHERE fe.is_active = TRUE
          AND fe.is_deleted = FALSE
        """.trimIndent()
        )

        if (searchModel != null) {
            if (!searchModel.code.isNullOrBlank()) {
                sql.append(" AND fe.code ILIKE ? ")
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
                sql.append(" AND fe.date >= ? ")
                params.add(searchModel.dateFrom!!)
            }
        }

        if (searchModel != null) {
            if (searchModel.dateTo != null) {
                sql.append(" AND fe.date <= ? ")
                params.add(searchModel.dateTo!!)
            }
        }

        sql.append(" ORDER BY fe.date DESC ")
        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }

}