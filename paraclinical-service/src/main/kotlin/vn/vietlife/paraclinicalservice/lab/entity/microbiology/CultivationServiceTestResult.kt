package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.CultivationStatusEnumType
import vn.vietlife.core.constant.outpatient.CultivationStatus
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult


@Entity
@Table(schema = "hms", name = "cultivation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Nuoi Cay/ DInh Danh
class CultivationServiceTestResult(
    @Type(CultivationStatusEnumType::class)
    @Column(columnDefinition = "hms.cultivation_status")
    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
) : AbstractServiceTestResult()