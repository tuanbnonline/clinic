package vn.vietlife.outpatientservice.business.register.entity.lis

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.register.entity.cls.AbnormalFlag
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime


enum class LisSpecimenTestStatus {
    PENDING, ANALYZING, RESULTED, ERROR
}

@Entity
@Table(name = "lis_specimen_test")
class LisSpecimenTest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var specimenId: Long? = null,

    var serviceId: Long? = null,

    var serviceCode: String? = null,

    var parameterId: Long? = null,

    var parameterCode: String? = null,

    var status: LisSpecimenTestStatus? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var normalRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,

    var resultTime: LocalDateTime? = null
) : BaseEntity()