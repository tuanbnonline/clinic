package vn.vietlife.customerservice.business.surveyanswer.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SearchSurveyResponseRequest

@Repository
interface SurveyResponseRepositoryCustom {

    fun buildExportSql(
        searchModel: SearchSurveyResponseRequest,
        params: MutableList<Any>
    ): String
}