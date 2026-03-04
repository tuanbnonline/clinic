package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.expense.FeeExpenseSearchModel

@Repository
interface FeeExpenseRepositoryCustom {

    fun buildExportSqlFeeExpense(
        searchModel: FeeExpenseSearchModel?,
        params: MutableList<Any>
    ): String

}