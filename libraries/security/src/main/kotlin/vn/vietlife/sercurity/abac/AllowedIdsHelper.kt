package vn.vietlife.sercurity.abac

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.util.*

@Component
class AllowedIdsHelper(
    private val jdbcClient: JdbcClient
) {

    /**
     * Build and run SELECT DISTINCT id FROM resource WHERE ... from scope (RESOURCE-only scope from getDataScope).
     * Returns null when scope is null (no filter); emptyList() when scope is empty or no IDs match.
     */
    fun getAllowedIds(resourceCode: String, scope: List<Map<String, List<Any>>>?): List<UUID>? {
        if (scope == null) return null
        if (scope.isEmpty()) return emptyList()
        return runResourceQuery(resourceCode, scope)
    }

    private fun runResourceQuery(resourceCode: String, resourceScope: List<Map<String, List<Any>>>): List<UUID>? {
        if (resourceScope.isEmpty()) return null
        val resource = loadResource(resourceCode) ?: return emptyList()
        val alias = resourceCode.lowercase()

        val allKeys = resourceScope.flatMap { it.keys }.toSet()
        val columnByKey = resolveColumns(resource.id, resourceCode, allKeys)
        if (columnByKey.isEmpty()) return emptyList()

        val sql = StringBuilder()
        sql.append("SELECT DISTINCT $alias.id FROM ${resource.schemaName}.${resource.tableName} $alias WHERE ")

        val params = mutableMapOf<String, Any>()
        val groupClauses = resourceScope.mapIndexedNotNull { gi, group ->
            val conditions = group.mapNotNull { (key, values) ->
                val column = columnByKey[key] ?: return@mapNotNull null
                if (values.isEmpty()) return@mapNotNull null
                val paramName = safeParamName(gi, key)
                params[paramName] = values
                "$alias.$column IN (:$paramName)"
            }
            if (conditions.isEmpty()) null else conditions.joinToString(" AND ")
        }
        if (groupClauses.isEmpty()) return emptyList()

        if (groupClauses.size == 1) {
            sql.append(groupClauses[0])
        } else {
            sql.append(groupClauses.joinToString(" OR ") { "($it)" })
        }

        var stmt = jdbcClient.sql(sql.toString())
        for ((name, value) in params) {
            stmt = stmt.param(name, value)
        }
        return stmt.query(UUID::class.java).list()
    }

    private fun loadResource(resourceCode: String): ResourceRow? {
        return jdbcClient.sql(
            """
            SELECT id, schema_name, table_name
            FROM system.sys_resource
            WHERE code = :code AND is_active = TRUE
            """.trimIndent()
        )
            .param("code", resourceCode)
            .query { rs, _ ->
                ResourceRow(
                    id = rs.getObject("id", UUID::class.java),
                    schemaName = rs.getString("schema_name"),
                    tableName = rs.getString("table_name")
                )
            }
            .optional()
            .orElse(null)
    }

    private fun resolveColumns(
        resourceId: UUID,
        resourceCode: String,
        keys: Set<String>
    ): Map<String, String> {
        if (keys.isEmpty()) return emptyMap()

        val attrCodes = keys.map { key ->
            val code = if (key.contains(".")) key else "${resourceCode}.${camelToUpperSnake(key)}"
            key to code
        }

        val codeToKey = attrCodes.associate { (key, code) -> code to key }
        val codeList = attrCodes.map { it.second }

        val rows = jdbcClient.sql(
            """
            SELECT code, name
            FROM system.sys_resource_attribute
            WHERE resource_id = :resourceId AND code IN (:codes) AND is_active = TRUE
            """.trimIndent()
        )
            .param("resourceId", resourceId)
            .param("codes", codeList)
            .query { rs, _ ->
                rs.getString("code") to rs.getString("name")
            }
            .list()

        return rows.mapNotNull { (code, name) ->
            val key = codeToKey[code] ?: return@mapNotNull null
            key to camelToSnake(name)
        }.toMap()
    }

    /** Safe JDBC param name: scope keys from SUBJECT/ENVIRONMENT may be attribute codes like "EXAMINATION.SITE_ID". */
    private fun safeParamName(groupIndex: Int, key: String): String =
        "g${groupIndex}_${key.replace(".", "_")}"

    private fun camelToUpperSnake(input: String): String =
        input.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").uppercase()

    private fun camelToSnake(input: String): String =
        input.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").lowercase()

    private data class ResourceRow(
        val id: UUID,
        val schemaName: String,
        val tableName: String
    )
}
