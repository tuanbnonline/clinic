package vn.vietlife.lisservice.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisAbnormalFlagEnumType
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


@Entity
@Table(schema = "hms", name = "specimen_test")
class SpecimenTest(
    @Id
    var id: UUID? = null,

    var sid: String? = null,

//    mỗi barcode liên kết với 1 item trong barcode list  specimen
    var barcode: String? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var status: String? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var normalRange: String? = null,

    @Type(LisAbnormalFlagEnumType::class)
    @Column(columnDefinition = "lis.abnormal_flag")
    var abnormalFlag: LisAbnormalFlag? = null,

    var resultTime: LocalDateTime? = null,
) : BaseEntity()