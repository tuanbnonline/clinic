package vn.vietlife.outpatientservice.business.register.entity.cls

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime


enum class SpecimenTestStatus {
    DRAFT, CONFIRM, CANCEL
}

@Entity
//@Immutable
@Table(name = "cls_specimen_test")
class ClsSpecimenTest(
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

    var normalRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,

    ) : BaseEntity()