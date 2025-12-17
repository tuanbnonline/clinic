package vn.vietlife.lisservice.business.system.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisTypeDataEnumType
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

/**
 * Giá trị tham chiếu cho chỉ tiêu xét nghiệm
 */
@Entity
@Table(schema = "hms", name = "lis_service_ref_range", schema = "system")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceRefRange(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var unit: String? = null,

    @Type(LisTypeDataEnumType::class)
    @Column(columnDefinition = "lis.type_data")
    var typeData: LisTypeData? = null,

    var splitData: Boolean? = null,

    var generateValue: String? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "json")
    var generateRange: ReferenceRangeValue? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "json")
    var maleRange: ReferenceRangeValue? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "json")
    var femaleRange: ReferenceRangeValue? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "json")
    var childRange: ReferenceRangeValue? = null,

    var description: String? = null,
) : SoftDeletableEntity()
