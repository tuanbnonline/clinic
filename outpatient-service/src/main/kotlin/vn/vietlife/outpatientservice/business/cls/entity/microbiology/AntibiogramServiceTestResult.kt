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
@Table(name = "cls_antibiogram_service_test_result")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
//XNVS Soi Tuoi/ Nhuom
class AntibiogramServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,
    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,
    var cultivationId: Long? = null,

    var methodId: Long? = null,

    @Column(columnDefinition = "TEXT")
    var note: String? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false
): BaseEntity()