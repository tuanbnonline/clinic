package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeExpenseSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeExpense
import java.util.*

@Repository
interface FeeExpenseRepository : JpaRepository<HmsFeeExpense, UUID> {

    @Query(
        value = """
       SELECT fe.id        AS id,
       fe.code          AS code,
       fe.received_name AS receivedName,
       fe.note      AS note,
       fe.total     AS total,
       fe.reason_id AS reasonId,
       fe.type      AS type,
       se.full_name AS employee,
       fe.date      AS date

FROM hms.fee_expense fe
         LEFT JOIN
     system.sys_user su ON fe.employee = su.id
         LEFT JOIN
     system.sys_employee se ON su.employee_id = se.id
WHERE fe.is_active = TRUE
  AND fe.is_deleted = FALSE
  AND
    (COALESCE(:#{#searchModel.code}, NULL) IS NULL or
     LOWER(UNACCENT(fe.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.code}, '%')))
  AND
    (COALESCE(:#{#searchModel.employee}, NULL) IS NULL or
     LOWER(UNACCENT(se.full_name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#searchModel.employee}, '%')))
  AND
    (COALESCE(:#{#searchModel.expenseFromDate}, NULL) IS NULL OR fe.date >= TO_DATE(:#{#searchModel.expenseFromDate}, 'YYYY-MM-DD'))
  AND
    (COALESCE(:#{#searchModel.expenseToDate}, NULL) IS NULL OR fe.date <= TO_DATE(:#{#searchModel.expenseToDate}, 'YYYY-MM-DD'))

ORDER BY fe.date DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: FeeExpenseSearchModel, pageable: Pageable): Page<FeeExpenseSearchDataModel>
}