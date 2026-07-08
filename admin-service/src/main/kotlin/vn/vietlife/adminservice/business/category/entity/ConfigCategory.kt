package vn.vietlife.adminservice.business.category.entity

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "CONFIG_CATEGORY", name = "Cấu hình danh mục")
@Entity
@Table(schema = "system", name = "sys_config_category")
class ConfigCategory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Column(unique = true)
    var code: String? = null,

    // QC-CRUD #4: cột system.sys_config_category.icon có trong DB nhưng entity thiếu
    // -> ConfigCategoryProjection đọc 'icon' làm GET /config-category 500 khi serialize.
    var icon: String? = null,

    var isActive: Boolean? = true,
    var label: String? = null,
    var configurable: Boolean? = false,
    var editable: Boolean? = true,
    var newable: Boolean? = true,
    var deletable: Boolean? = true,
    var exportable: Boolean? = true,

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var groupBy: MutableMap<String, Any> = HashMap(),

    @Type(JsonBinaryType::class)
    @Column(columnDefinition = "jsonb")
    var config: MutableList<MutableMap<String, Any>> = mutableListOf(),
)