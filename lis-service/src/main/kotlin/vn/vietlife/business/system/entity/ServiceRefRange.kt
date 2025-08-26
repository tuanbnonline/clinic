package vn.vietlife.business.system.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.shared.TypeData
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

/**
 * Giá trị tham chiếu cho chỉ tiêu xét nghiệm
 */
@Entity
@Table(name = "lis_service_ref_range", schema = "system")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceRefRange(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceId: UUID? = null,

    var servicesCode: String? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var unit: String? = null,

    @Enumerated(EnumType.STRING)
    var typeData: TypeData? = null,

    var splitData: Boolean = false,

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
