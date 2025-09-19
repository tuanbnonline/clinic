package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult
import java.util.UUID

@Entity
@Table(name = "micro_observation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Nuoi Cay/ DInh Danh
class MicroObservationServiceTestResult(
    var method: UUID? = null,

    @Column(columnDefinition = "TEXT")
    var observationText: String? = null,

    var wbcCount: UUID? = null,

    var rbcCount: UUID? = null,

    var epithelialCellCount: UUID? = null,

    var bacteriaCount: UUID? = null
) : ServiceTestResult()