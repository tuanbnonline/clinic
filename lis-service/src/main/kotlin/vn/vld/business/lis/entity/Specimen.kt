package vn.vld.business.lis.entity

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

enum class SpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
@Table(name = "specimen")
class Specimen(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var sid: String? = null,

    @JsonProperty(value = "register_order_id")
    var orderId: Long? = null,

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