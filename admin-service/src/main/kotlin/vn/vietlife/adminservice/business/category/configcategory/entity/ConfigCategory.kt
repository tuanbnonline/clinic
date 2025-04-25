package vn.vietlife.adminservice.business.category.configcategory.entity

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type

@Entity
@Table(name = "sys_config_category")
class ConfigCategory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(unique = true)
    var code: String? = null,

    var icon: String? = null,
    var isActive: Boolean? = true,
    var label: String? = null,
    var configurable: Boolean? = false,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var groupBy: MutableMap<String, Any> = HashMap(),

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var config: MutableList<MutableMap<String, Any>> = mutableListOf(),
)