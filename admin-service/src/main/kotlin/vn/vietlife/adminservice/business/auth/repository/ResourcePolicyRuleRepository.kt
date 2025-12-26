package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.auth.entity.ResourcePolicyRule
import java.util.*

interface ResourcePolicyRuleRepository : JpaRepository<ResourcePolicyRule, UUID> {
    fun findByPolicyIdAndIsDeletedFalseAndIsActiveTrue(policyId: UUID): List<ResourcePolicyRule>

    fun findByIsDeletedFalseAndIsActiveTrue(): List<ResourcePolicyRule>
}