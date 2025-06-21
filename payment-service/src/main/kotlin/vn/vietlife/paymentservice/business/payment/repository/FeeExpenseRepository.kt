package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeExpenseSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeExpense

@Repository
interface FeeExpenseRepository : JpaRepository<HmsFeeExpense, Long> {

    @Query(
        value = """
       SELECT fe.id        AS id,
       hp.full_name AS customerName,
       fe.note      AS note,
       fe.total     AS total,
       fe.reason_id AS reasonId,
       fe.type      AS type,
       se.full_name AS employee

FROM hms.hms_fee_expense fe
         LEFT JOIN hms.his_patient hp ON fe.received_id = hp.id
         LEFT JOIN
     system.sys_employee se ON fe.employee = se.id
WHERE fe.is_active = TRUE
  AND fe.is_deleted = FALSE
  AND hp.is_deleted = FALSE
  AND
    (coalesce(:#{#searchModel.code}, null) is null or
     lower(fe.code) like concat('%', lower(:#{#searchModel.code}), '%'))
  AND
    (coalesce(:#{#searchModel.employee}, null) is null or
     lower(se.name) like concat('%', lower(:#{#searchModel.employee}), '%'))
  AND
    (coalesce(:#{#searchModel.expenseFromDate}, null) IS NULL OR fe.created_at >= TO_TIMESTAMP(:#{#searchModel.expenseFromDate}, 'YYYY-MM-DD HH24:MI:SS'))
  AND
    (coalesce(:#{#searchModel.expenseToDate}, null) IS NULL OR fe.created_at <= TO_TIMESTAMP(:#{#searchModel.expenseToDate}, 'YYYY-MM-DD HH24:MI:SS'))

ORDER BY id DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: FeeExpenseSearchModel, pageable: Pageable): Page<FeeExpenseSearchDataModel>
}