package vn.vietlife.lisservice.business.lis.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisAbnormalFlagEnumType
import vn.vietlife.core.config.enum.LisTypeDataEnumType
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.utils.audit.BaseEntity
import java.util.*


@Entity
@Table(schema = "hms", name = "test_result")
class TestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var orderId: UUID? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    @Type(LisTypeDataEnumType::class)
    @Column(columnDefinition = "lis.type_data")
    var typeData: LisTypeData? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var referenceRange: String? = null,

    @Type(LisAbnormalFlagEnumType::class)
    @Column(columnDefinition = "lis.abnormal_flag")
    var abnormalFlag: LisAbnormalFlag? = null,
) : BaseEntity()