package vn.vld.business.system.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.SoftDeletableEntity
import vn.vld.shared.ResultValueType

/**
 * Giá trị tham chiếu cho chỉ tiêu xét nghiệm
 */
@Entity
@Table(name = "lis_service_ref_range", schema = "system")
class ServiceRefRange(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceId: Long? = null,

    var serviceCode: String? = null,

    var parameterId: Long? = null,

    var parameterCode: String? = null,

    @Enumerated(EnumType.STRING)
    var typeData: ResultValueType? = null,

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
