package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.utils.query.NativeQueryBuilder

@Repository
class SurveyTypeRepositoryCustomImpl: SurveyTypeRepositoryCustom {

    override fun buildExportSqlSurveyType(): Pair<String, List<Any>> {

        val qb = NativeQueryBuilder()

        qb.select("""
                surveyType.id,
                surveyType.code,
                surveyType.name
            """
        )

        qb.from("system.sys_survey_type surveyType")

        qb.where("surveyType.is_deleted = false")

        return qb.buildDataQuery()
    }
}