package vn.vietlife.customerservice.business.promotion.repository

import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO


interface MembershipCardRepositoryCustom {

    fun buildExportSql(
        search: SearchMembershipCardDTO,
    ): Pair<String, List<Any>>
}