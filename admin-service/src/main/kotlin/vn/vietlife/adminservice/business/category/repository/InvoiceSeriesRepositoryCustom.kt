package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import java.util.UUID

@Repository
interface InvoiceSeriesRepositoryCustom {

    fun buildExportSql(
        siteId: UUID?,
        searchModel: InvoiceSeriesSearchModel,
    ): Pair<String, List<Any>>

}