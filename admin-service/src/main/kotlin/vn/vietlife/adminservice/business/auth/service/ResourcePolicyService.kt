package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.dto.request.SearchPolicyRequest
import vn.vietlife.adminservice.business.auth.dto.response.EnumMeta
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicy
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicyRule
import vn.vietlife.adminservice.business.auth.exception.ResourcePolicyNotFoundException
import vn.vietlife.adminservice.business.auth.repository.ResourcePolicyRepository
import vn.vietlife.adminservice.business.auth.repository.ResourcePolicyRuleRepository
import vn.vietlife.adminservice.business.auth.sync.PolicyChangedEvent
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.impl.GroupCategoryService
import vn.vietlife.core.constant.*
import vn.vietlife.core.constant.customer.*
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
class ResourcePolicyService(
    private val resourcePolicyRepository: ResourcePolicyRepository,
    private val resourcePolicyRuleRepository: ResourcePolicyRuleRepository,
    private val categoryGroupService: GroupCategoryService,
    private val objectMapper: ObjectMapper,
    private val eventPublisher: ApplicationEventPublisher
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

    fun getAllPolicyActive() = resourcePolicyRepository.findByIsDeletedFalseAndIsActiveTrue()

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

        val savedPolicy = resourcePolicyRepository.save(policy)

        eventPublisher.publishEvent(PolicyChangedEvent())

        return savedPolicy
    }

    fun updatePolicy(policyId: UUID, policy: ResourcePolicy): ResourcePolicy {
        val resourcePolicy = resourcePolicyRepository.findByIdAndIsDeletedFalse(policyId)

        if (policy.code == null || policy.name == null || policy.targetResourceId == null || policy.targetActionId == null) {
            throw ResourcePolicyNotFoundException("resourcePolicyValidate", "Resource policy is not valid")
        }
        if (resourcePolicyRepository.existsByIdNotAndCodeAndIsDeletedFalse(policyId, policy.code!!)) {
            throw ResourcePolicyNotFoundException("resourcePolicyValidate", "Resource policy code is duplicated")
        }

        val savedPolicy = resourcePolicyRepository.save(resourcePolicy!!.apply {
            name = policy.name
            targetResourceId = policy.targetResourceId
            targetActionId = policy.targetActionId
            effect = policy.effect
            priority = policy.priority
            description = policy.description
            isActive = policy.isActive
        })

        eventPublisher.publishEvent(PolicyChangedEvent())

        return savedPolicy
    }

    fun deletePolicy(policyId: UUID): ResourcePolicy {
        val savedPolicy = resourcePolicyRepository.save(getPolicyById(policyId).apply { isDeleted = true })
        eventPublisher.publishEvent(PolicyChangedEvent())
        return savedPolicy
    }

    fun getAllRuleActive() = resourcePolicyRuleRepository.findByIsDeletedFalseAndIsActiveTrue()

    fun getRuleByPolicy(policyId: UUID) =
        resourcePolicyRuleRepository.findByPolicyIdAndIsDeletedFalseAndIsActiveTrue(policyId)

    fun savePolicyRules(policyId: UUID, rules: List<ResourcePolicyRule>): List<ResourcePolicyRule> {
        val savedRules = getRuleByPolicy(policyId).apply { forEach { it.isDeleted = true } }
        resourcePolicyRuleRepository.saveAll(savedRules)

        rules.forEach {
            it.policyId = policyId
            it.rightOperandValue = toJsonNode(it.rightOperandValue)
        }

        val newRules = resourcePolicyRuleRepository.saveAll(rules)

        eventPublisher.publishEvent(PolicyChangedEvent())

        return newRules
    }

    fun getSubjectAttributes() = listOf(
        "siteId",
        "userId",
        "employeeId",
        "departmentId",
        "specialtyId",
        "positionId",
        "roleIds",
        "userStatus",
        "employeeStatus",
    )

    fun getEnvironmentAttributes() = listOf(
        "time",
        "ip",
        "location"
    )

    fun enums() = listOf(
        ExaminationStatus::class,
        ExaminationDocType::class,
        ExamPrescriptionType::class,
        ExamConclusionTreatmentPlan::class,
        ExamNursingStatus::class,
        ExamPrescriptionStatus::class,
        ServiceCustomerComboStatus::class,
        AppointmentStatus::class,
        VoucherStatus::class,
        VoucherSerialStatus::class,
        MembershipCardStatus::class,
        MembershipSerialStatus::class,
        FeeStatus::class,
        RegisterStatus::class,
        RegisterServiceStatus::class,
        RegisterOrderStatus::class,
        RegisterOrderPaymentStatus::class,
        UserStatus::class,
        ServiceResultTestStatus::class,
        RegisterTypePolicy::class,
        FeeType::class,
        StockDocumentStatus::class,
        StockDocumentType::class,
    )

    fun getEnums(): List<EnumMeta> =
        enums().map { kClass ->
            val enumClass = kClass.java

            EnumMeta(
                code = enumClass.simpleName,
                name = "",
                values = enumClass.enumConstants
                    .map { (it as Enum<*>).name }
            )
        }

    fun getCategories() = CategoryType.entries.map { it.name }

    fun getCommonCategories() = categoryGroupService.getByCodeIn(CategoryGroupCode.entries.map { it.code })

    fun toJsonNode(value: Any?): JsonNode? {
        if (value == null) return null
        return objectMapper.valueToTree(value)
    }
}