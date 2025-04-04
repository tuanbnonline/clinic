package vn.vietlife.adminservice.business.category.config_ui.entity

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type

@Entity
@Table(name = "sys_config_ui")
class ConfigUI(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(unique = true)
    var code: String? = null,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var config: MutableList<MutableMap<String, Any>> = mutableListOf(),
    var icon: String? = null,
    var isActive: Boolean? = true,
    var label: String? = null,
)