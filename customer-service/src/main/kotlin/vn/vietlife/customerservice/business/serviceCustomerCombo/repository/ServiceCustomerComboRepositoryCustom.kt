package vn.vietlife.customerservice.business.serviceCustomerCombo.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.SearchServiceCustomerComboRequestDTO

@Repository
interface ServiceCustomerComboRepositoryCustom {

    fun buildExportSql(
        search: SearchServiceCustomerComboRequestDTO,
    ): Pair<String, List<Any>>

}