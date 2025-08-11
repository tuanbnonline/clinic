package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult

@Entity
@Table(name = "cls_micro_observation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Nuoi Cay/ DInh Danh
class MicroObservationServiceTestResult(
    var method: Long? = null,

    @Column(columnDefinition = "TEXT")
    var observationText: String? = null,

    var wbcCount: Int? = null,

    var rbcCount: Int? = null,

    var epithelialCellCount: Int? = null,

    var bacteriaCount: Long? = null
) : ServiceTestResult()