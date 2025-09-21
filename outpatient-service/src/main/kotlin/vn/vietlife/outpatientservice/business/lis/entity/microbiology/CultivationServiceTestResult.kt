package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult


enum class CultivationStatus {
    GREW, NO_GROWTH
}

@Entity
@Table(name = "cultivation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Nuoi Cay/ DInh Danh
class CultivationServiceTestResult(
    @Enumerated(EnumType.STRING)
    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
) : ServiceTestResult()