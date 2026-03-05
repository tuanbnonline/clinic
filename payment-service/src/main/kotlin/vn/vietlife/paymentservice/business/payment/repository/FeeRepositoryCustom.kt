package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterCompletePaymentSearchModel

@Repository
interface FeeRepositoryCustom {

    fun buildExportSqlFeeComplete(
        searchModel: RegisterCompletePaymentSearchModel?,
        feeType: FeeType? = FeeType.T,
        params: MutableList<Any>
    ): String

}