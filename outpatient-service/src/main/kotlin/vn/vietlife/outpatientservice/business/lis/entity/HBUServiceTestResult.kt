package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity

@Entity
//@Immutable
@Table(name = "cls_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class HBUServiceTestResult(

    var parameterId: Long? = null,

    var typeData: String? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var referenceRange: String? = null,

    var abnormalFlag: String? = null,

) : ServiceTestResult()