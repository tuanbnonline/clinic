package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCashOtherSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCashOther

@Repository
interface FeeCashOtherRepository : JpaRepository<HmsFeeCashOther, Long> {

    @Query(
        value = """
       SELECT fo.id         AS id,
       fo.code       AS code,
       fo.payer_name AS payerName,
       fo.note       AS note,
       fo.total      AS total,
       fo.reason_id  AS reasonId,
       fo.type       AS type,
       fo.fee_method AS feeMethod,
       se.full_name  AS employee,
       fo.date       AS date

FROM hms.hms_fee_cash_other fo
         LEFT JOIN
     system.sys_employee se ON fo.employee = se.id
WHERE fo.is_active = TRUE
  AND fo.is_deleted = FALSE
  AND (coalesce(:#{#searchModel.code}, null) is null or
       lower(fo.code) like concat('%', lower(:#{#searchModel.code}), '%'))
  AND (coalesce(:#{#searchModel.employee}, null) is null or
       lower(se.full_name) like concat('%', lower(:#{#searchModel.employee}), '%'))
  AND (coalesce(:#{#searchModel.fromDate}, null) IS NULL OR fo.date >= TO_DATE(:#{#searchModel.fromDate}, 'YYYY-MM-DD'))
  AND (coalesce(:#{#searchModel.toDate}, null) IS NULL OR fo.date <= TO_DATE(:#{#searchModel.toDate}, 'YYYY-MM-DD'))

ORDER BY id DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: FeeCashOtherSearchModel, pageable: Pageable): Page<FeeCashOtherSearchDataModel>
}