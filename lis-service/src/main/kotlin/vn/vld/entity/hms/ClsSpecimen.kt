package vn.vld.entity.hms

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

enum class SpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
//@Immutable
@Table(name = "cls_specimen", schema = "hms")
class ClsSpecimen(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var code: String? = null,

    var orderDetailId: Long? = null,

    var patientId: Long? = null,

    var registerId: Long? = null,

    var sampleType: Long? = null,

    var collectedTime: LocalDateTime? = null,

    var collectedBy: Long? = null,

    var barcode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenStatus,

    var labAnalyzerId: Long? = null,

    var lisBatchId: Long? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null
) : BaseEntity()