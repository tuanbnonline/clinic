package vn.vietlife.business.lis.entity

import com.fasterxml.jackson.annotation.JsonProperty
import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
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
    var id: UUID? = null,

    var sid: String? = null,

    @JsonProperty(value = "register_order_id")
    var orderId: UUID? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    var sampleType: UUID? = null,

    var collectedTime: LocalDateTime? = null,

    var collectedBy: UUID? = null,

    @Column(columnDefinition = "jsonb")
    @Type(JsonType::class)
    var barcode: MutableList<String>? = mutableListOf(),

    var status: String? = null,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null
) : BaseEntity()