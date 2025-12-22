package vn.vietlife.paraclinicalservice.business.entity


import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "service_result_radiology")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceResultRadiology(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var resultHeaderId: UUID? = null,

    var registerServiceId: UUID? = null,

    var accessionNo: String? = null,

    var studyDatetime: LocalDateTime? = null,

    var modality: Long? = null,

    var imageCount: Int? = null,

    var machineId: UUID? = null,

    var isFilmPrint: Boolean? = false,

    var storageExternal: Boolean? = false,

    @Column(columnDefinition = "TEXT")
    var reportText: String? = null,

    var reportTemplateId: UUID? = null,

    var pacsStudyUid: String? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb")
    var pacsSeriesInfo: String? = null,

    var note: String? = null
) : SoftDeletableEntity()