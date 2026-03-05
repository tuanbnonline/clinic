package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.cashother.FeeCashOtherSearchModel

@Repository
interface FeeCashOtherRepositoryCustom {

    fun buildExportSqlFeeIncome(
        searchModel: FeeCashOtherSearchModel?,
        params: MutableList<Any>
    ): String

}