package vn.vietlife.adminservice.business.auth.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.*
import org.hibernate.annotations.Formula
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ResourcePolicyEffectEnumType
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "RESOURCE_POLICY", name = "Chính sách phân quyền")
@JsonIgnoreProperties(
    value = [
        "createdAt",
        "createdBy",
        "lastUpdatedAt",
        "lastUpdatedBy"
    ]
)
@Entity
@Table(schema = "system", name = "sys_resource_policy")
class ResourcePolicy(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var targetResourceId: UUID? = null,
    var targetActionId: UUID? = null,
    @Type(ResourcePolicyEffectEnumType::class)
    @Column(columnDefinition = "system.resource_policy_effect")
    var effect: ResourcePolicyEffect? = ResourcePolicyEffect.DENY,
    var priority: Int? = 0,
    var description: String? = null,
    var isActive: Boolean? = true,
    @JsonIgnore
    var isDeleted: Boolean? = false,
) : BaseEntity() {
    @Formula("(SELECT r.name FROM system.sys_resource r WHERE r.id = target_resource_id)")
    var resourceName: String? = null

    @Formula("(SELECT a.name FROM system.sys_action a WHERE a.id = target_action_id)")
    var actionName: String? = null
}