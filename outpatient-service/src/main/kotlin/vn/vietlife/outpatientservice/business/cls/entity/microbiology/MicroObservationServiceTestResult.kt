package vn.vietlife.outpatientservice.business.cls.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "cls_micro_observation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
//XNVS Nuoi Cay/ DInh Danh
class MicroObservationServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,

    @Column(columnDefinition = "TEXT")
    var note: String? = null,

    var method: Long? = null,

    @Column(columnDefinition = "TEXT")
    var observationText: String? = null,

    var wbcCount: Int? = null,

    var rbcCount: Int? = null,

    var epithelialCellCount: Int? = null,

    var bacteriaCount: Long? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false

): BaseEntity()