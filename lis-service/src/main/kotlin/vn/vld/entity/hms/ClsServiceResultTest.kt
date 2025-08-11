package vn.vld.entity.hms

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vld.entity.system.AbnormalFlag
import vn.vld.entity.system.ResultValueType


@Entity
//@Immutable
@Table(name = "cls_service_test_result", schema = "hms")
class ClsServiceResultTest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    var parameterId: Long? = null,

    @Enumerated(EnumType.STRING)
    var typeData: ResultValueType? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var referenceRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null
) : BaseEntity()