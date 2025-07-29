package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity

@Entity
//@Immutable
@Table(name = "cls_service_test_result")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
class HBUServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    var parameterId: Long? = null,

    var typeData: String? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,
    var referenceRange: String? = null,

    var abnormalFlag: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()