package vn.vietlife.paymentservice.business.payment.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest

@Repository
interface InvoiceOrgRepositoryCustom {

    fun buildExportSql(
        searchModel: InvoiceOrgSearchRequest,
    ): Pair<String, List<Any>>

}