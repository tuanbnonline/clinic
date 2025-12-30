package vn.vietlife.abacservice.utils

import com.fasterxml.jackson.databind.JsonNode
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import vn.vietlife.core.constant.admin.ResourcePolicyOperandSource
import vn.vietlife.core.constant.admin.ResourcePolicyOperandType
import vn.vietlife.core.constant.admin.ResourcePolicyOperator
import vn.vietlife.core.payload.AbacResourcePolicy
import vn.vietlife.core.payload.AbacResourcePolicyRule
import java.util.*

class AbacUtils {
    companion object {
        fun evaluateRule(
            rule: AbacResourcePolicyRule,
            subject: Map<String, Any>,
            resource: Map<String, Any>,
            environment: Map<String, Any>
        ): Boolean {

            val left = resolveLeftValue(rule, subject, resource, environment)
            val right = resolveRightValue(rule, subject, resource, environment)

            val operator = rule.operator ?: return false
            return evaluateOperator(operator, left, right)
        }

        fun evaluatePolicy(
            policies: List<AbacResourcePolicy>,
            rulesByPolicy: Map<UUID, List<AbacResourcePolicyRule>>,
            subject: Map<String, Any>,
            resource: Map<String, Any>,
            environment: Map<String, Any>
        ): Boolean {

            val sorted = policies
                .sortedBy { it.priority }

            for (policy in sorted) {

                val rules = rulesByPolicy[policy.id] ?: continue

                val groupMatched = rules
                    .groupBy { it.groupOrder }
                    .any { (_, groupRules) ->
                        groupRules.all {
                            evaluateRule(
                                it, subject, resource, environment
                            )
                        }
                    }

                if (groupMatched) {
                    return policy.effect == ResourcePolicyEffect.PERMIT
                }
            }

            return false // default DENY
        }

        fun resolveLeftValue(
            rule: AbacResourcePolicyRule,
            subject: Map<String, Any>,
            resource: Map<String, Any>,
            env: Map<String, Any>
        ): Any? = when (rule.leftOperandSource) {
            ResourcePolicyOperandSource.SUBJECT -> subject[rule.leftOperandAttribute]
            ResourcePolicyOperandSource.RESOURCE -> resource[rule.leftOperandAttribute]
            ResourcePolicyOperandSource.ENVIRONMENT -> env[rule.leftOperandAttribute]
            else -> null
        }

        fun resolveRightValue(
            rule: AbacResourcePolicyRule,
            subject: Map<String, Any>,
            resource: Map<String, Any>,
            env: Map<String, Any>
        ): Any? = when (rule.rightOperandType) {
            ResourcePolicyOperandType.STATIC_VALUE -> parseJson(rule.rightOperandValue)
            ResourcePolicyOperandType.ENUM_VALUE, ResourcePolicyOperandType.CATEGORY_VALUE, ResourcePolicyOperandType.COMMON_CATEGORY_VALUE ->
                rule.rightOperandValue

            ResourcePolicyOperandType.SUBJECT_ATTRIBUTE ->
                subject[rule.rightOperandValue!!.asText()]

            ResourcePolicyOperandType.RESOURCE_ATTRIBUTE ->
                resource[rule.rightOperandValue!!.asText()]

            ResourcePolicyOperandType.ENVIRONMENT_ATTRIBUTE ->
                env[rule.rightOperandValue!!.asText()]

            else -> null
        }

        fun evaluateOperator(
            operator: ResourcePolicyOperator,
            left: Any?,
            right: Any?
        ): Boolean = when (operator) {
            ResourcePolicyOperator.EQ -> left == right
            ResourcePolicyOperator.NE -> left != right

            ResourcePolicyOperator.GT -> compare(left, right) > 0
            ResourcePolicyOperator.GTE -> compare(left, right) >= 0
            ResourcePolicyOperator.LT -> compare(left, right) < 0
            ResourcePolicyOperator.LTE -> compare(left, right) <= 0

            ResourcePolicyOperator.IN -> when {
                right is Collection<*> && left !is Collection<*> ->
                    right.contains(left)

                right is Collection<*> && left is Collection<*> ->
                    left.any { right.contains(it) }

                else -> false
            }

            ResourcePolicyOperator.NOT_IN ->
                right is Collection<*> && !right.contains(left)

            ResourcePolicyOperator.CONTAINS -> when {
                left is String && right is String -> left.contains(right)
                left is Collection<*> && right != null -> left.contains(right)
                else -> false
            }

            ResourcePolicyOperator.STARTS_WITH ->
                left is String && right is String && left.startsWith(right)

            ResourcePolicyOperator.ENDS_WITH ->
                left is String && right is String && left.endsWith(right)
        }

        @Suppress("UNCHECKED_CAST")
        fun compare(left: Any?, right: Any?): Int {
            val (l, r) = normalize(left, right)
            if (l == null || r == null) return Int.MIN_VALUE
            val lc = l as? Comparable<Any> ?: return Int.MIN_VALUE
            return lc.compareTo(r)
        }

        fun parseJson(node: JsonNode?): Any? {
            if (node == null || node.isNull) return null

            return when {
                node.isTextual -> node.asText()
                node.isInt -> node.asInt()
                node.isLong -> node.asLong()
                node.isFloat || node.isDouble -> node.asDouble()
                node.isBoolean -> node.asBoolean()

                node.isArray -> node.map { parseJson(it) }

                node.isObject -> node.fields().asSequence()
                    .associate { it.key to parseJson(it.value) }

                else -> null
            }
        }

        fun normalize(left: Any?, right: Any?): Pair<Any?, Any?> {
            if (left is Int && right is Long) return left.toLong() to right
            if (left is Long && right is Int) return left to right.toLong()
            if (left is Int && right is Double) return left.toDouble() to right
            if (left is Double && right is Int) return left to right.toDouble()
            return left to right
        }
    }
}