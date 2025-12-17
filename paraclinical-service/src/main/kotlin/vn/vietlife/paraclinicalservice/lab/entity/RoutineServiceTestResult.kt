package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import java.util.*

@Entity
//@Immutable
@Table(schema = "hms", name = "routine_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class RoutineServiceTestResult(

    var parameterId: UUID? = null,

    var typeData: String? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var referenceRange: String? = null,

    var abnormalFlag: String? = null,

    var labAnalyzerCode: String? = null,

    ) : AbstractServiceTestResult()