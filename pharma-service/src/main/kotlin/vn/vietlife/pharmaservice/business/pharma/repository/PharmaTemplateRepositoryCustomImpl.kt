package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.stereotype.Repository
import vn.vietlife.constant.MAX_EXPORT_ROWS
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import java.util.*

@Repository
class PharmaTemplateRepositoryCustomImpl: PharmaTemplateRepositoryCustom {

    override fun buildExportSqlPharmaTemplate(
        type: PharmaTemplateType?,
        pharmaTemplateName: String,
        ownerId: UUID?,
        hasAllowedIds: Boolean,
        allowedIds: List<UUID>,
        userStatus: String,
        params: MutableList<Any>
    ): String {

        val sql = StringBuilder(
            """
        SELECT pt.id            AS id,
               pt.protocol_id   AS protocolId,
               pt.type          AS type,
               pt.pharma_type   AS pharmaType,
               pt.code          AS code,
               pt.name          AS name,
               pt.is_private    AS isPrivate,
               pt.scope         AS scope,
               pt.owner_id      AS ownerId,
               e.full_name      AS ownerName,
               pt.speciality_id AS specialityId,
               c.name           AS specialityName,
               pt.note          AS note,
               ee.full_name     AS createdBy,
               pt.created_at    AS createdAt
        FROM hms.pharma_template pt
             LEFT JOIN system.sys_employee e
                 ON e.id = pt.owner_id
                AND e.is_active = true
                AND e.is_deleted = false
             LEFT JOIN system.sys_category c
                 ON c.id = pt.speciality_id
                AND c.is_active = true
                AND c.is_deleted = false
             LEFT JOIN system.sys_user u
                 ON u.id = pt.created_by
                AND u.status = CAST(? AS system.user_status)
             LEFT JOIN system.sys_employee ee
                 ON ee.id = u.employee_id
                AND ee.is_active = true
                AND ee.is_deleted = false
        WHERE pt.is_deleted = false
        """.trimIndent()
        )

        params.add(userStatus)

        if (type != null) {
            sql.append(" AND pt.type = CAST(? AS hms.pharma_template_type) ")
            params.add(type.name)
        }

        if (!pharmaTemplateName.isNullOrBlank() && pharmaTemplateName != "%") {
            sql.append(" AND pt.name ILIKE ? ")
            params.add("%${pharmaTemplateName.trim()}%")
        }

        if (ownerId != null) {
            sql.append(" AND pt.owner_id = ? ")
            params.add(ownerId)
        }

        if (hasAllowedIds && allowedIds.isNotEmpty()) {
            sql.append(" AND pt.id IN (${allowedIds.joinToString(",") { "?" }}) ")
            params.addAll(allowedIds)
        }

        sql.append(" LIMIT ? ")
        params.add(MAX_EXPORT_ROWS)

        return sql.toString()
    }
}