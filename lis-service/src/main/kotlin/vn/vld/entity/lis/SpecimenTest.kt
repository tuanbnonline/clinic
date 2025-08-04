package vn.vld.entity.lis

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vld.entity.system.AbnormalFlag
import java.time.LocalDateTime


enum class SpecimenTestStatus {
    PENDING, ANALYZING, RESULTED, ERROR
}

@Entity
@Table(name = "specimen_test")
class LisSpecimenTest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var sid: String? = null,

    var serviceId: Long? = null,

    var serviceCode: String? = null,

    var parameterId: Long? = null,

    var parameterCode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenTestStatus? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var normalRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,

    var resultTime: LocalDateTime? = null
) : BaseEntity()