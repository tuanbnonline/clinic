package vn.vietlife.adminservice.business.auth.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.auth.dto.request.SearchPolicyRequest
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicy
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicyRule
import vn.vietlife.adminservice.business.auth.service.ResourcePolicyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/resource-policies")
class ResourcePolicyController(
    private val resourcePolicyService: ResourcePolicyService,
) {
    @GetMapping("search")
    fun search(searchPolicyRequest: SearchPolicyRequest, pageable: Pageable) =
        BaseResponse(resourcePolicyService.searchPolicy(searchPolicyRequest, pageable))

    @GetMapping("{policyId}")
    fun getPolicy(@PathVariable policyId: UUID) = BaseResponse(resourcePolicyService.getPolicyById(policyId))

    @GetMapping("resource-action")
    fun getPolicyByResourceAction(resourceId: UUID, actionId: UUID) =
        BaseResponse(resourcePolicyService.getPolicyByResourceAction(resourceId, actionId))

    @PostMapping("")
    fun createPolicy(@RequestBody resourcePolicy: ResourcePolicy) =
        BaseResponse(resourcePolicyService.createPolicy(resourcePolicy))

    @PutMapping("{policyId}")
    fun updatePolicy(@PathVariable policyId: UUID, @RequestBody resourcePolicy: ResourcePolicy) =
        BaseResponse(resourcePolicyService.updatePolicy(policyId, resourcePolicy))

    @DeleteMapping("{policyId}")
    fun deletePolicy(@PathVariable policyId: UUID) = BaseResponse(resourcePolicyService.deletePolicy(policyId))

    @GetMapping("{policyId}/rules")
    fun getPolicyRules(@PathVariable policyId: UUID) = BaseResponse(resourcePolicyService.getRuleByPolicy(policyId))

    @PostMapping("{policyId}/rules")
    fun savePolicyRules(@PathVariable policyId: UUID, @RequestBody rules: List<ResourcePolicyRule>) =
        BaseResponse(resourcePolicyService.savePolicyRules(policyId, rules))

    @GetMapping("subject-attributes")
    fun getSubjectAttributes() = BaseResponse(resourcePolicyService.getSubjectAttributes())

    @GetMapping("environment-attributes")
    fun getEnvironmentAttributes() = BaseResponse(resourcePolicyService.getEnvironmentAttributes())

    @GetMapping("enums")
    fun getEnums() = BaseResponse(resourcePolicyService.getEnums())

    @GetMapping("categories")
    fun getCategories() = BaseResponse(resourcePolicyService.getCategories())

    @GetMapping("common-categories")
    fun getCommonCategories() = BaseResponse(resourcePolicyService.getCommonCategories())
}