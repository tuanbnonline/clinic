package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

enum class SpecimenStatus {
    NEW, COLLECTED, SENT, ANALYZING, COMPLETED
}

@Entity
//@Immutable
@Table(name = "cls_specimen")
@SQLRestriction("is_deleted = FALSE AND AND is_active = true")
class Specimen(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var sid: String? = null,

    var registerOrderId: Long? = null,

    var patientId: Long? = null,

    var registerId: Long? = null,

    var sampleType: Long? = null,

    var orderBy: Long? = null,
    var orderAt: LocalDateTime? = null,

    var collectedAt: LocalDateTime? = null,

    var collectedBy: Long? = null,

    var barcode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenStatus? = null,

    var labAnalyzerId: Long? = null,

    var lisBatchId: Long? = null,

    var resultReceivedAt: LocalDateTime? = null,

    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()