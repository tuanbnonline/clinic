package vn.vietlife.adminservice.business.auth.entity

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.entity.ICategory
import java.util.*

@Entity
@Table(schema = "system", name = "sys_resource_attribute")
class ResourceAttribute(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    @Column(unique = true, nullable = false)
    var code: String? = null,
    @JsonIgnore
    var name: String? = null,
    @JsonIgnore
    var resourceId: UUID? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
) : ICategory

