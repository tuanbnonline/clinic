package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.AbnormalFlagEnumType
import vn.vietlife.core.config.enum.SpecimenTestStatusEnumType
import vn.vietlife.core.constant.outpatient.AbnormalFlag
import vn.vietlife.core.constant.outpatient.SpecimenTestStatus
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


@Entity
//@Immutable
@Table(name = "specimen_test")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class SpecimenTest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

//    mỗi barcode liên kết với 1 item trong barcode list  specimen
    var barcode: String? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    @Type(SpecimenTestStatusEnumType::class)
    @Column(columnDefinition = "hms.specimen_test_status")
    var status: SpecimenTestStatus? = null,
    var typeData: String? = null,
    var unit: String? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null,

    @Type(AbnormalFlagEnumType::class)
    @Column(columnDefinition = "hms.abnormal_flag")
    var abnormalFlag: AbnormalFlag? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,

    ) : BaseEntity()