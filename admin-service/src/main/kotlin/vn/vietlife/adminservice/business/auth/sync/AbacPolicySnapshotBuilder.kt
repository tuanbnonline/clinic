package vn.vietlife.adminservice.business.auth.sync

import org.springframework.stereotype.Component
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicy
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicyRule
import vn.vietlife.adminservice.business.auth.service.ResourcePolicyService
import vn.vietlife.adminservice.business.auth.service.ResourceService
import vn.vietlife.adminservice.business.category.service.impl.ActionService
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import vn.vietlife.core.payload.AbacResourcePolicy
import vn.vietlife.core.payload.AbacResourcePolicyRule
import vn.vietlife.core.payload.request.SyncPolicyRequest

@Component
class AbacPolicySnapshotBuilder(
    private val resourcePolicyService: ResourcePolicyService,
    private val resourceService: ResourceService,
    private val actionService: ActionService
) {

    fun build(): List<SyncPolicyRequest> {

        val policies = resourcePolicyService.getAllPolicyActive()
        val rules = resourcePolicyService.getAllRuleActive()
        val actions = actionService.getAllActions()
        val resources = resourceService.getAllActive()

        val actionCodeById = actions.associate { it.id to it.code }
        val resourceCodeById = resources.associate { it.id to it.code }

        val rulesByPolicyId = rules
            .filter { it.isActive == true && it.isDeleted != true }
            .filter { it.policyId != null }
            .groupBy { it.policyId!! }

        return policies
            .filter { it.isActive == true && it.isDeleted != true }
            .filter {
                it.id != null &&
                        it.targetResourceId != null &&
                        it.targetActionId != null &&
                        resourceCodeById.containsKey(it.targetResourceId) &&
                        actionCodeById.containsKey(it.targetActionId)
            }
            .groupBy {
                resourceCodeById[it.targetResourceId!!]!! to
                        actionCodeById[it.targetActionId!!]!!
            }
            .map { (key, policyGroup) ->

                val (resourceCode, actionCode) = key

                val abacPolicies = policyGroup.map { policy ->
                    mapToAbacPolicy(policy, rulesByPolicyId[policy.id])
                }

                SyncPolicyRequest(
                    resourceCode = resourceCode,
                    actionCode = actionCode,
                    policies = abacPolicies
                )
            }
    }

    private fun mapToAbacPolicy(
        policy: ResourcePolicy,
        rules: List<ResourcePolicyRule>?
    ): AbacResourcePolicy {

        val abacRules = rules
            .orEmpty()
            .filter { it.isActive == true && it.isDeleted != true }
            .mapNotNull { rule ->

                val leftSource = rule.leftOperandSource ?: return@mapNotNull null
                val leftAttr = rule.leftOperandAttribute ?: return@mapNotNull null
                val operator = rule.operator ?: return@mapNotNull null
                val rightType = rule.rightOperandType ?: return@mapNotNull null
                val groupOrder = rule.groupOrder ?: return@mapNotNull null
                val ruleOrder = rule.ruleOrder ?: return@mapNotNull null

                AbacResourcePolicyRule(
                    leftOperandSource = leftSource,
                    leftOperandAttribute = leftAttr,
                    operator = operator,
                    rightOperandType = rightType,
                    rightOperandValue = rule.rightOperandValue,
                    groupOrder = groupOrder,
                    ruleOrder = ruleOrder
                )
            }

        return AbacResourcePolicy(
            id = policy.id!!,
            effect = policy.effect ?: ResourcePolicyEffect.DENY,
            priority = policy.priority ?: 0,
            rules = abacRules
        )
    }
}
