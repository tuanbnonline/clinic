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


enum class CultivationStatus {
    GREW, NO_GROWTH
}

@Entity
@Table(name = "cls_cultivation_service_test_result")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
//XNVS Soi Tuoi/ Nhuom
class CultivationServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    @Column(columnDefinition = "TEXT")
    var note: String? = null,
    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,
    var method: Long? = null,

    var cultivationStatus: CultivationStatus? = null,
    var noGrowthDuration: Int? = null,
    var organismId: Long? = null,
    var quantity: Long? = null,
    var identificationMethod: Long? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false

): BaseEntity()