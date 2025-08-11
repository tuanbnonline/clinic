package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult


enum class CultivationStatus {
    GREW, NO_GROWTH
}

@Entity
@Table(name = "cls_cultivation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
class CultivationServiceTestResult(
    var practiceMethod: Long? = null,
    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
) : ServiceTestResult()