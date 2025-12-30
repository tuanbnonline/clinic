package vn.vietlife.adminservice.business.auth.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.auth.service.ResourceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/resources")
class ResourceController(
    private val resourceService: ResourceService,
) {
    @GetMapping("{resourceId}/attributes")
    fun getAttributes(@PathVariable("resourceId") resourceId: UUID) =
        BaseResponse(resourceService.getResourceAttributes(resourceId))

    @GetMapping("attributes/by-policy/{policyId}")
    fun getAttributesByPolicy(@PathVariable("policyId") policyId: UUID) =
        BaseResponse(resourceService.getResourceAttributesByPolicy(policyId))

    @PostMapping("{resourceId}/attributes")
    fun saveAttributes(@PathVariable("resourceId") resourceId: UUID, @RequestBody attributeIds: List<UUID>) =
        BaseResponse(resourceService.saveResourceAttributes(resourceId, attributeIds))
}