package vn.vld.entity.hms

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vld.entity.system.AbnormalFlag
import java.time.LocalDateTime


enum class SpecimenTestStatus {
    PENDING, ANALYZING, RESULTED, ERROR
}

@Entity
//@Immutable
@Table(name = "cls_specimen_test", schema = "hms")
class SpecimenTest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var specimenId: Long? = null,

    var serviceId: Long? = null,

    var serviceCode: String? = null,

    var parameterId: Long? = null,

    var parameterCode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenTestStatus? = null,

    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var unit: String? = null,

    var referenceRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,


    ) : BaseEntity()