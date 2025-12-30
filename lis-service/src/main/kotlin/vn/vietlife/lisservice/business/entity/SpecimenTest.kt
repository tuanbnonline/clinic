package vn.vietlife.lisservice.business.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


@Entity
@Table(schema = "lis", name = "specimen_test")
class SpecimenTest(
    @Id
    var id: UUID? = null,

    var sid: String? = null,

    @Column(columnDefinition = "jsonb")
    @Type(JsonType::class)
    var barcode: MutableList<String>? = mutableListOf(), //1 Dịch vụ xét nghiệm có nhiều barcode khi gửi ngoài

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var status: String? = null,
    var typeData: String? = null,
    var unit: String? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null,


    var abnormalFlag: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()