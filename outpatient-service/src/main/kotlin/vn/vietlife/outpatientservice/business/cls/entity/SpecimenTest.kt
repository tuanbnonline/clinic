package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime


enum class SpecimenTestStatus {
    DRAFT, CONFIRM, CANCEL
}

@Entity
//@Immutable
@Table(name = "cls_specimen_test")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
class SpecimenTest(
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

    var unit: String? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false

) : BaseEntity()