package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import java.time.LocalDateTime

@Repository
interface InvoiceHeaderRepositoryCustom {

    fun buildExportSql(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        searchModel: InvoiceHeaderSearchModel,
        params: MutableList<Any>
    ): String

}