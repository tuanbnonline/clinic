package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ServiceResultTestStatusEnumType
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "result_cancel_reason")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ResultCancelReason : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
    var serviceResultHeaderId: UUID? = null
    var cancelUser: UUID? = null
    var cancelTime: LocalDateTime? = null
    var cancelReason: String? = null
}


