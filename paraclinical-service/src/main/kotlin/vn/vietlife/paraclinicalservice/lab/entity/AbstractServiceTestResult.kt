package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ServiceResultTestStatusEnumType
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*


@MappedSuperclass
abstract class AbstractServiceTestResult(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var resultHeaderId: UUID? = null,

    var serviceId: UUID? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "hms.service_result_test_status")
    @Type(ServiceResultTestStatusEnumType::class)
    var status: ServiceResultTestStatus? = null,

    @Column(length = 5000)
    var note: String? = null,
) : SoftDeletableEntity()


