package vn.vietlife.adminservice.business.auth.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.databind.JsonNode
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ResourcePolicyOperandSourceEnumType
import vn.vietlife.core.config.enum.ResourcePolicyOperandTypeEnumType
import vn.vietlife.core.config.enum.ResourcePolicyOperatorEnumType
import vn.vietlife.core.constant.admin.ResourcePolicyOperandSource
import vn.vietlife.core.constant.admin.ResourcePolicyOperandType
import vn.vietlife.core.constant.admin.ResourcePolicyOperator
import vn.vietlife.core.payload.AbacResourcePolicyRule
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "system", name = "sys_resource_policy_rule")
class ResourcePolicyRule(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var policyId: UUID? = null,

    @Type(ResourcePolicyOperandSourceEnumType::class)
    @Column(columnDefinition = "system.resource_policy_operand_source")
    var leftOperandSource: ResourcePolicyOperandSource? = null,
    var leftOperandAttribute: String? = null,

    @Type(ResourcePolicyOperatorEnumType::class)
    @Column(columnDefinition = "system.resource_policy_operator")
    var operator: ResourcePolicyOperator? = null,

    @Type(ResourcePolicyOperandTypeEnumType::class)
    @Column(columnDefinition = "system.resource_policy_operand_type")
    var rightOperandType: ResourcePolicyOperandType? = null,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var rightOperandValue: JsonNode? = null,

    var groupOrder: Int? = null,
    var ruleOrder: Int? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    @JsonIgnore
    var isDeleted: Boolean? = false,
    @JsonIgnore
    override var createdAt: LocalDateTime? = null,
    @JsonIgnore
    override var createdBy: UUID? = null,
    @JsonIgnore
    override var lastUpdatedAt: LocalDateTime? = null,
    @JsonIgnore
    override var lastUpdatedBy: UUID? = null,
) : BaseEntity() {
    fun toAbacResourcePolicyRule(rule: ResourcePolicyRule) = AbacResourcePolicyRule(
        rule.id,
        rule.leftOperandSource,
        rule.leftOperandAttribute,
        rule.operator,
        rule.rightOperandType,
        rule.rightOperandValue,
        rule.groupOrder,
        rule.ruleOrder,
    )
}