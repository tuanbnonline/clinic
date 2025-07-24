package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "cls_microbiology_service_test")
internal class ClsMicrobiologyServiceTest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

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