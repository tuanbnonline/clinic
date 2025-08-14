package vn.vietlife.adminservice.business.category.entity

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import java.util.*

@Entity
@Table(name = "sys_config_category")
class ConfigCategory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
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