package vn.vietlife.adminservice.business.category.entity

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import java.util.*

@Entity
@Table(schema = "system", name = "sys_config_category")
class ConfigCategory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Column(unique = true)
    var code: String? = null,

    var isActive: Boolean? = true,
    var label: String? = null,
    var configurable: Boolean? = false,
    var editable: Boolean? = true,
    var newable: Boolean? = true,
    var deletable: Boolean? = true,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var groupBy: MutableMap<String, Any> = HashMap(),

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var config: MutableList<MutableMap<String, Any>> = mutableListOf(),
)