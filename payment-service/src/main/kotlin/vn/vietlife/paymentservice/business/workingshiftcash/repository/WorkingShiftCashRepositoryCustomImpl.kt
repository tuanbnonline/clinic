package vn.vietlife.paymentservice.business.workingshiftcash.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.SearchWorkingShiftCashRequest
import java.time.LocalDateTime
import java.util.*

@Repository
class WorkingShiftCashRepositoryCustomImpl: WorkingShiftCashRepositoryCustom {

    override fun buildExportSqlWorkingShiftCash(
        siteIdLogin: UUID?,
        search: SearchWorkingShiftCashRequest,
        staffCloseShiftFrom: LocalDateTime?,
        staffCloseShiftTo: LocalDateTime?,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
        select working_shift_cash.id as id,
               working_shift_cash.status as status,
               working_shift_cash_category.code as shiftCode,
               working_shift_cash.opened_at as openedAt,
               open_by_employee.full_name as openedBy,
               working_shift_cash.closed_at as closedAt,
               close_by_employee.full_name as closedBy,
               COALESCE(working_shift_cash.opening_cash, 0) as openingCash,
               COALESCE(working_shift_cash.expected_cash, 0) as expectedCash,
               COALESCE(working_shift_cash.withdrawn_cash, 0) as withdrawnCash,
               COALESCE(working_shift_cash.remaining_cash, 0) as remainingCash
        from hms.working_shift_cash working_shift_cash
             left join system.sys_category working_shift_cash_category
                 on working_shift_cash_category.id = working_shift_cash.working_shift_id
             left join system.sys_employee open_by_employee 
                 on open_by_employee.id = working_shift_cash.opened_by
             left join system.sys_employee close_by_employee 
                 on close_by_employee.id = working_shift_cash.closed_by
        where working_shift_cash.is_deleted = false
          and working_shift_cash.is_active = true
        """.trimIndent()
        )

        if (siteIdLogin != null ) {
            sql.append(" and working_shift_cash.site_id = ? ")
            params.add(siteIdLogin)
        }

        if (!search.shiftCode.isNullOrBlank() && search.shiftCode != "null") {
            sql.append(" AND working_shift_cash_category.code ILIKE ? ")
            params.add("%${search.shiftCode!!.lowercase()}%")
        }

        if (!search.staffOpenShift.isNullOrBlank() && search.staffOpenShift != "null") {
            sql.append(" AND unaccent(open_by_employee.full_name) ILIKE unaccent(?) ")
            params.add("%${search.staffOpenShift!!.lowercase()}%")
        }

        if (staffCloseShiftFrom != null) {
            sql.append(" AND working_shift_cash.closed_at >= ? ")
            params.add(staffCloseShiftFrom)
        }

        if (staffCloseShiftTo != null) {
            sql.append(" AND working_shift_cash.closed_at <= ? ")
            params.add(staffCloseShiftTo)
        }

        sql.append(" ORDER BY working_shift_cash.created_at DESC ")
        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }
}