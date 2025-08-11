package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

enum class SpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
//@Immutable
@Table(name = "cls_specimen")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class Specimen(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

    var registerOrderId: UUID? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    var sampleType: Long? = null,

    var orderBy: Long? = null,
    var orderAt: LocalDateTime? = null,

    var collectedAt: LocalDateTime? = null,
    var collectedBy: Long? = null,

    var barcode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenStatus? = null,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()