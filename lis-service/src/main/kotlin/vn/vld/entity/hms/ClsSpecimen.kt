package vn.vld.entity.hms

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*

enum class SpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
//@Immutable
@Table(name = "cls_specimen", schema = "hms")
class ClsSpecimen(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var code: String? = null,

    var orderDetailId: UUID? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    var sampleType: Long? = null,

    var collectedTime: LocalDateTime? = null,

    var collectedBy: Long? = null,

    var barcode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenStatus,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null
) : BaseEntity()