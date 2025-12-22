package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "service_process")
class ServiceProcess(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var registerServiceId: UUID? = null,
    var status: RegisterServiceStatus? = null,
): BaseEntity() {
}