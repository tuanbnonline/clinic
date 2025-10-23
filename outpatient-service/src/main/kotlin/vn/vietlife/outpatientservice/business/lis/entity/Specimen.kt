package vn.vietlife.outpatientservice.business.lis.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime
import java.util.*

enum class SpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
//@Immutable
@Table(name = "specimen")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class Specimen(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

    var registerOrderId: UUID? = null,

    var patientId: UUID? = null,

    var registerId: UUID? = null,

    // id loại mẫu bệnh phẩm trong danh mục dùng chung SAMPLE_TYPE
    // tiep nhan mau nguoi dung se chon tren UI
    var sampleType: UUID? = null,


    var orderBy: UUID? = null,
    var orderAt: LocalDateTime? = null,

    var collectedAt: LocalDateTime? = null,
    var collectedBy: UUID? = null,

    var receivedBy: UUID? = null, //nguoi nhan mau
    var receivedAt: LocalDateTime? = null,

    @Column(columnDefinition = "jsonb")
    @Type(JsonType::class)
    var barcode: MutableList<String>? = mutableListOf(),

    @Enumerated(EnumType.STRING)
    var status: SpecimenStatus? = null,

    var labAnalyzerId: UUID? = null,

    var lisBatchId: UUID? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null,
) : SoftDeletableEntity()