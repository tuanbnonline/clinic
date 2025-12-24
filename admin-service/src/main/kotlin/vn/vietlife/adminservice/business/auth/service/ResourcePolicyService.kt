package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.dto.request.SearchPolicyRequest
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicy
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicyRule
import vn.vietlife.adminservice.business.auth.exception.ResourcePolicyNotFoundException
import vn.vietlife.adminservice.business.auth.repository.ResourcePolicyRepository
import vn.vietlife.adminservice.business.auth.repository.ResourcePolicyRuleRepository
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class ResourcePolicyService(
    private val resourcePolicyRepository: ResourcePolicyRepository,
    private val resourcePolicyRuleRepository: ResourcePolicyRuleRepository,
    private val objectMapper: ObjectMapper
) {
    fun searchPolicy(searchModel: SearchPolicyRequest, pageable: Pageable): Page<ResourcePolicy> {
        val code = StringFormat.addWildcards(searchModel.code)
        val name = StringFormat.addWildcards(searchModel.name)

        return resourcePolicyRepository.searchPolicies(
            code,
            name,
            searchModel.targetResourceId,
            searchModel.targetActionId,
            searchModel.effect,
            pageable
        )
    }

    fun getPolicyById(policyId: UUID): ResourcePolicy =
        resourcePolicyRepository.findByIdAndIsDeletedFalse(policyId)
            ?: throw ResourcePolicyNotFoundException("resourcePolicyNotFound", "Resource policy not found")

    fun getPolicyByResourceAction(resourceId: UUID, actionId: UUID) =
        resourcePolicyRepository.findByTargetResourceIdAndTargetActionIdAndIsDeletedFalseAndIsActiveTrue(
            resourceId,
            actionId
        )

    fun createPolicy(policy: ResourcePolicy): ResourcePolicy {
        if (policy.code == null || policy.name == null || policy.targetResourceId == null || policy.targetActionId == null) {
            throw ResourcePolicyNotFoundException("resourcePolicyValidate", "Resource policy is not valid")
        }
        if (resourcePolicyRepository.existsByCodeAndIsDeletedFalse(policy.code!!)) {
            throw ResourcePolicyNotFoundException("resourcePolicyValidate", "Resource policy code is duplicated")
        }
        return resourcePolicyRepository.save(policy)
    }

    fun updatePolicy(policyId: UUID, policy: ResourcePolicy): ResourcePolicy {
        val resourcePolicy = resourcePolicyRepository.findByIdAndIsDeletedFalse(policyId)

        if (policy.code == null || policy.name == null || policy.targetResourceId == null || policy.targetActionId == null) {
            throw ResourcePolicyNotFoundException("resourcePolicyValidate", "Resource policy is not valid")
        }
        if (resourcePolicyRepository.existsByIdNotAndCodeAndIsDeletedFalse(policyId, policy.code!!)) {
            throw ResourcePolicyNotFoundException("resourcePolicyValidate", "Resource policy code is duplicated")
        }
        return resourcePolicyRepository.save(resourcePolicy!!.apply {
            name = policy.name
            targetResourceId = policy.targetResourceId
            targetActionId = policy.targetActionId
            effect = policy.effect
            priority = policy.priority
            description = policy.description
            isActive = policy.isActive
        })
    }

    fun deletePolicy(policyId: UUID) = resourcePolicyRepository.save(getPolicyById(policyId).apply { isDeleted = true })

    fun getRuleByPolicy(policyId: UUID) =
        resourcePolicyRuleRepository.findByPolicyIdAndIsDeletedFalseAndIsActiveTrue(policyId)

    fun savePolicyRules(policyId: UUID, rules: List<ResourcePolicyRule>): List<ResourcePolicyRule> {
        val savedRules = getRuleByPolicy(policyId).apply { forEach { it.isDeleted = true } }
        resourcePolicyRuleRepository.saveAll(savedRules)

        rules.forEach {
            it.policyId = policyId
            it.rightOperandValue = toJsonNode(it.rightOperandValue)
        }
        return resourcePolicyRuleRepository.saveAll(rules)
    }

    fun getSubjectAttributes() = listOf(
        "siteId",
        "userId",
        "employeeId",
        "departmentId",
        "specialtyId",
        "positionId",
        "role",
        "userStatus",
        "employeeStatus",
    )

    fun getEnvironmentAttributes() = listOf(
        "time",
        "ip",
        "location"
    )

    fun toJsonNode(value: Any?): JsonNode? {
        if (value == null) return null
        return objectMapper.valueToTree(value)
    }
}