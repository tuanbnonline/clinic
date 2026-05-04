package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository

@Repository
interface SurveyTypeRepositoryCustom {

    fun buildExportSqlSurveyType(
    ): Pair<String, List<Any>>
}