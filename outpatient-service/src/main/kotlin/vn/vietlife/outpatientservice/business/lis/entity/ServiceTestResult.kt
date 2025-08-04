package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.SoftDeletableEntity

@MappedSuperclass
abstract class ServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceHeaderId: Long? = null,

    var serviceId: Long? = null,

    @Enumerated(EnumType.STRING)
    var status: ServiceResultTestStatus? = null,

    @Column(length = 5000)
    var note: String? = null,
) : SoftDeletableEntity()