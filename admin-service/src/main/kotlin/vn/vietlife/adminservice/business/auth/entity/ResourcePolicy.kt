package vn.vietlife.adminservice.business.auth.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ResourcePolicyEffectEnumType
import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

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
    var effect: ResourcePolicyEffect? = null,
    var priority: Int? = 0,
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
) : BaseEntity()