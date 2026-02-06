package vn.vietlife.lisservice.business.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.Comment
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisAbnormalFlagEnumType
import vn.vietlife.core.config.enum.LisTypeDataEnumType
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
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
    @Comment("bổ sung trường specimen_test. is_executed , mặc định = 1\n" +
            "Khi người dùng chọn chỉ số gửi ngoài => update specimen_test. is_executed = 0\n" +
            "Khi máy chạy thì chỉ chạy những chỉ số có trường specimen_test. is_executed = 1")
    var isExecuted: Boolean? = true,
    var status: String? = null,

    @Type(LisTypeDataEnumType::class)
    @Column(columnDefinition = "lis.type_data")
    var typeData: LisTypeData? = null,

    var unit: String? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null,

    @Type(LisAbnormalFlagEnumType::class)
    @Column(columnDefinition = "lis.abnormal_flag")
    var abnormalFlag: LisAbnormalFlag? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()