package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicy
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import java.util.*

interface ResourcePolicyRepository : JpaRepository<ResourcePolicy, UUID> {
    @Query(
        """
            SELECT rp FROM ResourcePolicy rp
            WHERE 
                unaccent(rp.code) ILIKE unaccent(:code)
                AND unaccent(rp.name) ILIKE unaccent(:name)
                AND (:resourceId IS NULL OR rp.targetResourceId = :resourceId)
                AND (:actionId IS NULL OR rp.targetActionId = :actionId)
                AND rp.effect = COALESCE(:effect, rp.effect)
                AND rp.isDeleted = FALSE
            ORDER BY rp.effect, rp.priority
    """
    )
    fun searchPolicies(
        code: String,
        name: String,
        resourceId: UUID?,
        actionId: UUID?,
        effect: ResourcePolicyEffect?,
        pageable: Pageable
    ): Page<ResourcePolicy>

    fun findByIsDeletedFalseAndIsActiveTrue(): List<ResourcePolicy>

    fun existsByCodeAndIsDeletedFalse(code: String): Boolean
    fun existsByIdNotAndCodeAndIsDeletedFalse(id: UUID, code: String): Boolean

    fun findByIdAndIsDeletedFalse(policyId: UUID): ResourcePolicy?

    fun findByTargetResourceIdAndTargetActionIdAndIsDeletedFalseAndIsActiveTrue(
        resourceId: UUID,
        actionId: UUID
    ): List<ResourcePolicy>
}