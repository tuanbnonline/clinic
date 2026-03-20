package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchSurveyRequestDTO

@Repository
class SurveyRepositoryCustomImpl: SurveyRepositoryCustom {

    override fun buildExportSql(
        searchModel: SearchSurveyRequestDTO,
        params: MutableList<Any>
    ): String {
        val sql = StringBuilder()

        sql.append(
            """
        SELECT 
            survey.id,
            survey.code,
            survey.name,
            survey.description,
            survey.is_active         AS isActive,
            survey.order_num         AS orderNum,
            survey.survey_type_id    AS surveyTypeId,
            st.name             AS surveyTypeName,
            survey.created_at        AS createdAt,
            survey.emp_created_id    AS empCreatedId,
            e.full_name         AS empCreatedName
        FROM system.sys_survey survey
        LEFT JOIN system.sys_survey_type st
            ON survey.survey_type_id = st.id 
            AND st.is_deleted = false 
            AND st.is_active = true
        LEFT JOIN system.sys_employee e 
            ON survey.emp_created_id = e.id 
            AND e.is_deleted = false 
            AND e.is_active = true
        WHERE survey.is_deleted = false
        """.trimIndent()
        )

        if (!searchModel.keyword.isNullOrBlank() && searchModel.keyword != "null") {
            sql.append(
                """ AND (
                survey.code ILIKE ?
                OR survey.name ILIKE ?
            )
            """
            )
            val keyword = "%${searchModel.keyword.trim().lowercase()}%"
            params.add(keyword)
            params.add(keyword)
        }

        if (searchModel.isActive != null) {
            sql.append(" AND survey.is_active = ? ")
            params.add(searchModel.isActive)
        }

        sql.append(" ORDER BY survey.last_updated_at DESC ")

        return sql.toString()
    }

}