package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO

@Repository
interface SurveyRepositoryCustom {

    fun buildExportSql(
        searchModel: SearchSurveyRequestDTO,
        params: MutableList<Any>
    ): String

}