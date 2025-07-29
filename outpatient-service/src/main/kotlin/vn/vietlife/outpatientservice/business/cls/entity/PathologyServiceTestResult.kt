package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction

@Entity
@Table(name = "cls_pathology_service_test_result")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
//XNGPB
class PathologyServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,

    @Column(columnDefinition = "TEXT")
    var note: String? = null,

    @Column(columnDefinition = "TEXT")
    var grossDescription: String? = null,

    @Column(columnDefinition = "TEXT")
    var microscopicDescription: String? = null,

    @Column(columnDefinition = "TEXT")
    var histopathologicalDiagnosis: String? = null,

    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false

)