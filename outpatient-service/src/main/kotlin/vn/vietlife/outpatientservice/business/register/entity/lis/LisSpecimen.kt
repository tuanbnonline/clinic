package vn.vld.entity.lis

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

enum class LisSpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
@Table(name = "lis_specimen")
class LisSpecimen(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var code: String? = null,

    var orderId: Long? = null,

    var patientId: Long? = null,

    var registerId: Long? = null,

    var sampleType: Long? = null,

    var collectedTime: LocalDateTime? = null,

    var collectedBy: Long? = null,

    var barcode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: LisSpecimenStatus,

    var labAnalyzerId: Long? = null,

    var lisBatchId: Long? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null
) : BaseEntity()