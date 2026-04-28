package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel

@Repository
interface ExamReasonRepositoryCustom {

    fun buildExportSql(
        search: SearchModel,
    ): Pair<String, List<Any>>
}
