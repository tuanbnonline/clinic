package vn.vietlife.outpatientservice.business.register.entity.cls

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

enum class ClsServiceResultTestStatus {
    DRAFT, CONFIRM, CANCEL
}

@Entity
//@Immutable
@Table(name = "cls_service_test_result")
class ClsServiceResultTest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var sid: String? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    var parameterId: Long? = null,

    var typeData: String? = null,

    var resultValue: String? = null,

    var unit: String? = null,
    @Enumerated(EnumType.STRING)
    var status: ClsServiceResultTestStatus? = null,
    var referenceRange: String? = null,

    var abnormalFlag: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()