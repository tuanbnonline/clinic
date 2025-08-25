package vn.vietlife.business.lis.entity

import com.fasterxml.jackson.annotation.JsonProperty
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
@Table(name = "specimen")
class Specimen(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

    @JsonProperty(value = "register_order_id")
    var orderId: UUID? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    var sampleType: UUID? = null,

    var collectedTime: LocalDateTime? = null,

    var collectedBy: UUID? = null,

    var barcode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenStatus,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null
) : BaseEntity()