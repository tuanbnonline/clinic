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
import vn.vld.entity.system.ResultValueType
import java.util.*


@Entity
//@Immutable
@Table(name = "cls_service_test_result", schema = "hms")
class ClsServiceResultTest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceHeaderId: UUID? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    @Enumerated(EnumType.STRING)
    var typeData: ResultValueType? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var referenceRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null
) : BaseEntity()