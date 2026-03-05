package vn.vietlife.customerservice.business.pricePolicy.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest

@Repository
interface PricePolicyRepositoryCustom {

    fun buildExportSqlPricePolicy(
        search: SearchPricePolicyRequest,
        params: MutableList<Any>
    ): String

}