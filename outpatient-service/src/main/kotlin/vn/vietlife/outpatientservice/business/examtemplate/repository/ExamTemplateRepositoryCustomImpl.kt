package vn.vietlife.outpatientservice.business.examtemplate.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.SearchExamTemplate

@Repository
class ExamTemplateRepositoryCustomImpl: ExamTemplateRepositoryCustom {

    override fun buildExportSql(
        search: SearchExamTemplate,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
        SELECT et.created_at as createdAt,
                et.code as code,
                et.name as name,
                et.note as note,
                et.id as id,
                et.service_id as serviceId,
                et.is_public as isPublic,
                et.created_by as createdBy,
                et.owner as owner,
                et.is_deleted as isDeleted,
                et.is_active as isActive,
               s.name AS serviceName,
               e.full_name AS ownerName,
               createdBy.full_name AS createdByName
        FROM hms.exam_template et
            LEFT JOIN system.sys_service s
                ON et.service_id = s.id
               AND s.is_deleted = false
            LEFT JOIN system.sys_employee e
                ON et.owner = e.id
               AND e.is_deleted = false
            LEFT JOIN system.sys_user u
                ON et.created_by = u.id
            LEFT JOIN system.sys_employee createdBy
                ON u.employee_id = createdBy.id
               AND createdBy.is_deleted = false
        WHERE et.is_deleted = false
        """.trimIndent()
        )

        if (!search.keyword.isNullOrBlank()) {
            sql.append(
                """
                    AND (
                        unaccent(et.code) ILIKE '%' || unaccent(?::text) || '%'
                        OR unaccent(et.name) ILIKE '%' || unaccent(?::text) || '%'
                    )
                    """
            )
            params.add(search.keyword!!.trim())
            params.add(search.keyword!!.trim())
        }

        if (!search.serviceName.isNullOrBlank()) {
            sql.append(
                """
            AND unaccent(s.name) ILIKE concat('%', unaccent(CAST(? AS text)), '%')
            """.trimIndent()
            )
            params.add(search.serviceName!!.trim())
        }

        if (!search.ownerName.isNullOrBlank()) {
            sql.append(
                """
            AND unaccent(e.full_name) ILIKE concat('%', unaccent(CAST(? AS text)), '%')
            """.trimIndent()
            )
            params.add(search.ownerName!!.trim())
        }

        sql.append(" ORDER BY et.last_updated_at, et.created_at DESC ")
        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }

}