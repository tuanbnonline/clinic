package vn.vld.entity.hms

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import vn.vld.entity.system.AbnormalFlag
import java.time.LocalDateTime
import java.util.*


enum class SpecimenTestStatus {
    PENDING, ANALYZING, RESULTED, ERROR
}

@Entity
//@Immutable
@Table(name = "cls_specimen_test", schema = "hms")
class SpecimenTest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var specimenId: UUID? = null,

    var serviceId: UUID? = null,

    var serviceCode: String? = null,

    var parameterId: UUID? = null,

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