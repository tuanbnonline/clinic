package vn.vietlife.customerservice.business.surveyanswer.repository

import org.springframework.stereotype.Repository
import vn.vietlife.customerservice.business.surveyanswer.dto.request.SearchSurveyResponseRequest

@Repository
class SurveyResponseRepositoryCustomImpl: SurveyResponseRepositoryCustom {

    override fun buildExportSql(
        searchModel: SearchSurveyResponseRequest,
        params: MutableList<Any>
    ): String {
        val sql = StringBuilder()

        sql.append(
            """
        SELECT
            sr.id AS id,
            sr.code AS code,
            sr.name AS name,
            sr.description AS description,
            sr.is_active AS isActive,
            sr.order_num AS orderNum,
            sr.survey_id AS surveyId,
            s.name AS surveyName,
            sr.patient_id AS patientId,
            '' AS patientName,
            sr.register_id AS registerId,
            sr.exam_id AS examId,
            sr.is_confirmed AS isConfirmed,
            sr.customer_name AS customerName,
            sr.phone_number AS phoneNumber,
            sr.submitted_at AS submittedAt
        FROM hms.survey_response sr
        LEFT JOIN system.sys_survey s ON s.id = sr.survey_id
        WHERE 1 = 1
        """.trimIndent()
        )

        if (!searchModel.keyword.isNullOrBlank() && searchModel.keyword != "null") {
            sql.append(" AND s.name ILIKE ? ")
            params.add("%${searchModel.keyword.trim().lowercase()}%")
        }

        if (!searchModel.surveyName.isNullOrBlank() && searchModel.surveyName != "null") {
            sql.append(" AND s.name ILIKE ? ")
            params.add("%${searchModel.surveyName.trim().lowercase()}%")
        }

        if (!searchModel.customerName.isNullOrBlank() && searchModel.customerName != "null") {
            sql.append(" AND sr.customer_name ILIKE ? ")
            params.add("%${searchModel.customerName.trim().lowercase()}%")
        }

        if (!searchModel.phoneNumber.isNullOrBlank() && searchModel.phoneNumber != "null") {
            sql.append(" AND sr.phone_number ILIKE ? ")
            params.add("%${searchModel.phoneNumber.trim().lowercase()}%")
        }

        //sql.append(" ORDER BY sr.submitted_at DESC ")

        return sql.toString()
    }

}