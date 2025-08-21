package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.FeeCashOtherSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCashOther
import java.util.*

@Repository
interface FeeCashOtherRepository : JpaRepository<HmsFeeCashOther, UUID> {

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

FROM hms.fee_cash_other fo
         LEFT JOIN
     system.sys_user su ON fo.employee = su.id
         LEFT JOIN
     system.sys_employee se ON su.employee_id = se.id
WHERE fo.is_active = TRUE
  AND fo.is_deleted = FALSE
  AND (coalesce(:#{#searchModel.code}, null) is null or
       lower(unaccent(fo.code)) like concat('%', lower(unaccent(:#{#searchModel.code})), '%'))
  AND (coalesce(:#{#searchModel.employee}, null) is null or
       lower(unaccent(se.full_name)) like concat('%', lower(unaccent(:#{#searchModel.employee})), '%'))
  AND (coalesce(:#{#searchModel.fromDate}, null) IS NULL OR fo.date >= TO_DATE(:#{#searchModel.fromDate}, 'YYYY-MM-DD'))
  AND (coalesce(:#{#searchModel.toDate}, null) IS NULL OR fo.date <= TO_DATE(:#{#searchModel.toDate}, 'YYYY-MM-DD'))

ORDER BY fo.date DESC;
    """,
        nativeQuery = true
    )
    fun search(searchModel: FeeCashOtherSearchModel, pageable: Pageable): Page<FeeCashOtherSearchDataModel>
}