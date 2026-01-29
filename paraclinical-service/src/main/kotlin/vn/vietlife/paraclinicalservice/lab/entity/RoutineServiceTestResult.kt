package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisAbnormalFlagEnumType
import vn.vietlife.core.config.enum.LisTypeDataEnumType
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import java.util.*

@Entity
//@Immutable
@Table(schema = "hms", name = "routine_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class RoutineServiceTestResult(
    var parameterId: UUID? = null,
    @Type(LisTypeDataEnumType::class)
    @Column(columnDefinition = "lis.type_data")
    var typeData: LisTypeData? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var referenceRange: String? = null,

    @Type(LisAbnormalFlagEnumType::class)
    @Column(columnDefinition = "lis.abnormal_flag")
    var abnormalFlag: LisAbnormalFlag? = null,

    var labAnalyzerCode: String? = null,

    ) : AbstractServiceTestResult()