package vn.vietlife.adminservice.business.auth.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.adminservice.business.auth.entity.ResourceAttribute
import vn.vietlife.adminservice.business.auth.exception.ResourcePolicyNotFoundException
import vn.vietlife.adminservice.business.auth.repository.ResourceAttributeRepository
import vn.vietlife.adminservice.business.auth.repository.ResourcePolicyRepository
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.ResourceNotFoundException
import vn.vietlife.adminservice.business.category.exception.ResourceValidateException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class ResourceService(
    override val repository: ResourceRepository, objectMapper: ObjectMapper,
    private val resourceAttributeRepository: ResourceAttributeRepository,
    private val resourcePolicyRepository: ResourcePolicyRepository,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val permissionService: PermissionService
) : ACategoryService<Resource>(
    repository,
    objectMapper
) {
    // Self-injection để tránh self-invocation issue với @Transactional
    @Autowired
    @Lazy
    private lateinit var self: ResourceService
    override val categoryType: CategoryType
        get() = CategoryType.RESOURCE


    override fun create(entity: Resource): Resource {
        if (entity.code == null) {
            throw ResourceValidateException("codeEmpty", "Resource code is empty")
        }
        val resource = repository.findByCode(entity.code!!)
        if (resource != null) {
            entity.id = resource.id
            entity.isActive = true
        }

        val saved = repository.save(entity)
        // Sync permissions khi Resource được tạo/cập nhật
        self.syncPermissionsForResource(saved)
        return saved
    }
    
    override fun afterAudit(entity: Resource) {
        // Sync permissions khi Resource được cập nhật
        self.syncPermissionsForResource(entity)
    }
    
    /**
     * Sync cả RoleMenuAction và UserRoleMenuAction khi Resource thay đổi
     */
    @org.springframework.transaction.annotation.Transactional
    fun syncPermissionsForResource(resource: Resource) {
        println("[ResourceService] syncPermissionsForResource: resourceId=${resource.id}, code=${resource.code}")
        
        // Sync UserRoleMenuAction (sẽ tự động sync từ UserRole → RolePermission → Permission → Resource → Menu)
        userRoleMenuActionService.syncUserRoleMenuActions()
        
        // Sync RoleMenuAction cho tất cả Permission thuộc Resource này
        if (resource.id != null) {
            permissionService.syncRoleMenuActionsForResource(resource.id!!)
        }
        
        println("[ResourceService] syncPermissionsForResource: Completed syncing for resourceId=${resource.id}")
    }

    fun getResourceAttributes(resourceId: UUID) = resourceAttributeRepository.findByResourceId(resourceId)

    fun getResourceAttributesByPolicy(policyId: UUID): List<ResourceAttribute> {
        val policy = resourcePolicyRepository.findById(policyId).orElseThrow {
            ResourcePolicyNotFoundException(
                "policyNotFound",
                "Resource Policy not found for policyId $policyId"
            )
        }

        return if (policy.targetResourceId == null) {
            listOf()
        } else {
            getResourceAttributes(policy.targetResourceId!!)
        }
    }

    fun saveResourceAttributes(resourceId: UUID, attributeIds: List<UUID>): List<ResourceAttribute> {
        val attributes = resourceAttributeRepository.findByResourceId(resourceId)

        attributes.forEach { attribute ->
            run {
                attribute.isActive = attributeIds.contains(attribute.id)
            }
        }

        return resourceAttributeRepository.saveAll(attributes)
    }

    fun getAllActive() = repository.findByIsActiveTrue()
    fun getById(resourceId: UUID): Resource = repository.findById(resourceId)
        .orElseThrow { ResourceNotFoundException("resourceNotFound", "Resource $resourceId not found") }
}
