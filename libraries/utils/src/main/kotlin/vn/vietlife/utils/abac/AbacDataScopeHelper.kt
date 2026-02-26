package vn.vietlife.utils.abac

import com.fasterxml.jackson.databind.JsonNode
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.admin.ResourcePolicyOperandSource
import vn.vietlife.core.constant.admin.ResourcePolicyOperandType
import java.util.*

@Component
class AbacDataScopeHelper(
    private val subjectExtractor: SubjectExtractor,
    private val environmentExtractor: EnvironmentExtractor,
    private val jdbcTemplate: JdbcTemplate
) {

    /**
     * Returns scope groups for data-level filtering. Scope only from RESOURCE rules.
     * SUBJECT/ENVIRONMENT rules only evaluate true/false: if any is false in a group, that group is excluded.
     * Returns null when no rules, or when at least one group passed SUBJECT/ENVIRONMENT but had no RESOURCE rules (bỏ qua allowedIds).
     * Returns empty list when all groups failed SUBJECT/ENVIRONMENT (allowedRegisterIds = [] => no rows).
     */
    fun getDataScope(resourceCode: String, action: Action): List<Map<String, List<Any>>>? {
        val subject = subjectExtractor.extract()
        val environment = environmentExtractor.extract()
        val rules = loadResourceRules(resourceCode, action)
        if (rules.isEmpty()) return null

        val groups = rules.groupBy { it.groupOrder }
        var hasPassingGroupWithNoResource = false

        val scope = groups.mapNotNull { (_, groupRules) ->
            for (rule in groupRules) {
                when (rule.leftOperandSource) {
                    ResourcePolicyOperandSource.SUBJECT -> if (!evaluateSubjectOrEnvironment(rule, subject, environment, subject)) return@mapNotNull null
                    ResourcePolicyOperandSource.ENVIRONMENT -> if (!evaluateSubjectOrEnvironment(rule, subject, environment, environment)) return@mapNotNull null
                    else -> {}
                }
            }

            val groupScope = mutableMapOf<String, MutableList<Any>>()
            for (rule in groupRules) {
                val (resourceAttr, scopeValue) = resolveScopeResource(rule, subject, environment) ?: continue
                val values = toList(scopeValue)
                if (values.isNotEmpty()) {
                    groupScope.getOrPut(resourceAttr) { mutableListOf() }.addAll(values)
                }
            }
            if (groupScope.isEmpty()) {
                hasPassingGroupWithNoResource = true
                return@mapNotNull null
            }
            groupScope.mapValues { it.value.toList() }
        }.filter { it.isNotEmpty() }

        return if (scope.isEmpty() && hasPassingGroupWithNoResource) null else scope
    }

    /** SUBJECT/ENVIRONMENT: compare left (subject or env attribute) with resolved right value; return true only if equal. */
    private fun evaluateSubjectOrEnvironment(
        rule: PolicyRuleRow,
        subject: Map<String, Any>,
        environment: Map<String, Any>,
        context: Map<String, Any>
    ): Boolean {
        val leftAttr = rule.leftOperandAttribute ?: return false
        val leftValue = context[leftAttr] ?: return false
        val rightValue = resolveRightValue(rule, subject, environment) ?: return false
        return valuesEqual(leftValue, rightValue)
    }

    private fun valuesEqual(left: Any, right: Any): Boolean {
        val leftList = toList(left)
        val rightList = toList(right)
        if (rightList.size == 1) return leftList.any { itemEqual(it, rightList[0]) }
        return leftList.any { l -> rightList.any { itemEqual(l, it) } }
    }

    private fun itemEqual(a: Any?, b: Any?): Boolean {
        if (a == null && b == null) return true
        if (a == null || b == null) return false
        if (a is UUID && b is UUID) return a == b
        return a.toString() == b.toString()
    }

    private fun loadResourceRules(resourceCode: String, action: Action): List<PolicyRuleRow> {
        val actionCode = action.name
        return jdbcTemplate.query(
            """
            SELECT
                r.left_operand_source,
                r.left_operand_attribute,
                r.operator,
                r.right_operand_type,
                r.right_operand_value,
                r.group_order,
                r.rule_order
            FROM system.sys_resource_policy_rule r
            JOIN system.sys_resource_policy p ON p.id = r.policy_id
            JOIN system.sys_resource res ON res.id = p.target_resource_id
            JOIN system.sys_action act ON act.id = p.target_action_id
            WHERE res.code = ?
              AND act.code = ?
              AND p.is_active = TRUE AND p.is_deleted = FALSE
              AND r.is_active = TRUE AND r.is_deleted = FALSE
            ORDER BY r.group_order, r.rule_order
            """.trimIndent(),
            { rs, _ ->
                PolicyRuleRow(
                    leftOperandSource = rs.getString("left_operand_source")
                        ?.let { runCatching { ResourcePolicyOperandSource.valueOf(it) }.getOrNull() },
                    leftOperandAttribute = rs.getString("left_operand_attribute"),
                    rightOperandType = rs.getString("right_operand_type")
                        ?.let { runCatching { ResourcePolicyOperandType.valueOf(it) }.getOrNull() },
                    rightOperandValue = rs.getString("right_operand_value")?.trimJsonQuotes(),
                    groupOrder = rs.getInt("group_order")
                )
            },
            resourceCode,
            actionCode
        )
    }

    /** RESOURCE only: returns Pair(resourceAttributeName, scopeValue) for scope. */
    private fun resolveScopeResource(
        rule: PolicyRuleRow,
        subject: Map<String, Any>,
        environment: Map<String, Any>
    ): Pair<String, Any>? {
        if (rule.leftOperandSource != ResourcePolicyOperandSource.RESOURCE) return null
        val key = rule.leftOperandAttribute ?: return null
        val value = resolveRightValue(rule, subject, environment) ?: return null
        return key to value
    }

    private fun resolveRightValue(rule: PolicyRuleRow, subject: Map<String, Any>, environment: Map<String, Any>): Any? {
        return when (rule.rightOperandType) {
            ResourcePolicyOperandType.SUBJECT_ATTRIBUTE -> {
                val attrName = rule.rightOperandValue ?: return null
                subject[attrName]
            }
            ResourcePolicyOperandType.ENVIRONMENT_ATTRIBUTE -> {
                val attrName = rule.rightOperandValue ?: return null
                environment[attrName]
            }
            ResourcePolicyOperandType.STATIC_VALUE -> {
                parseStaticValue(rule.rightOperandValue)
            }
            ResourcePolicyOperandType.ENUM_VALUE -> {
                parseStaticValue(rule.rightOperandValue)
            }
            ResourcePolicyOperandType.CATEGORY_VALUE,
            ResourcePolicyOperandType.COMMON_CATEGORY_VALUE -> {
                parseUuidValue(rule.rightOperandValue)
            }
            else -> null
        }
    }

    private fun parseUuidValue(raw: String?): Any? {
        if (raw.isNullOrBlank()) return null
        return try {
            val mapper = com.fasterxml.jackson.databind.ObjectMapper()
            val node: JsonNode = mapper.readTree(raw)
            when {
                node.isTextual -> UUID.fromString(node.asText())
                node.isArray -> node.mapNotNull {
                    if (it.isTextual) runCatching { UUID.fromString(it.asText()) }.getOrNull() else null
                }
                else -> runCatching { UUID.fromString(raw) }.getOrNull()
            }
        } catch (_: Exception) {
            runCatching { UUID.fromString(raw) }.getOrNull()
        }
    }

    private fun parseStaticValue(raw: String?): Any? {
        if (raw.isNullOrBlank()) return null
        return try {
            val mapper = com.fasterxml.jackson.databind.ObjectMapper()
            val node: JsonNode = mapper.readTree(raw)
            parseJsonNode(node)
        } catch (_: Exception) {
            raw
        }
    }

    private fun parseJsonNode(node: JsonNode): Any? {
        return when {
            node.isNull -> null
            node.isTextual -> node.asText()
            node.isInt -> node.asInt()
            node.isLong -> node.asLong()
            node.isDouble -> node.asDouble()
            node.isBoolean -> node.asBoolean()
            node.isArray -> node.mapNotNull { parseJsonNode(it) }
            else -> node.asText()
        }
    }

    private fun toList(value: Any): List<Any> {
        return when (value) {
            is Collection<*> -> value.filterNotNull()
            is Array<*> -> value.filterNotNull()
            else -> listOf(value)
        }
    }

    private fun String.trimJsonQuotes(): String =
        if (startsWith("\"") && endsWith("\"") && length >= 2) substring(1, length - 1) else this

    private data class PolicyRuleRow(
        val leftOperandSource: ResourcePolicyOperandSource?,
        val leftOperandAttribute: String?,
        val rightOperandType: ResourcePolicyOperandType?,
        val rightOperandValue: String?,
        val groupOrder: Int
    )
}
