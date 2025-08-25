package vn.vietlife.business.lis.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.shared.AbnormalFlag
import vn.vietlife.shared.ResultValueType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*


@Entity
@Table(name = "test_result")
class TestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var orderId: UUID? = null,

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