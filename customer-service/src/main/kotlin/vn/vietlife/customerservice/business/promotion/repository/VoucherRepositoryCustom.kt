package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest

@Repository
interface VoucherRepositoryCustom {

    fun buildExportSql(
        search: SearchVoucherRequest,
    ): Pair<String, List<Any>>
}