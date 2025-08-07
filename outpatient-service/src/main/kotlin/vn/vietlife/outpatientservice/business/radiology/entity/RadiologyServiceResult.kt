package vn.vietlife.outpatientservice.business.radiology.entity

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime

@Entity
@Table(name = "cls_radiology_service_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class RadiologyServiceResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var resultHeaderId: Long? = null,

    var registerServiceId: Long? = null,

    var accessionNo: String? = null,

    var studyDatetime: LocalDateTime? = null,

    var modality: Long? = null,

    var imageCount: Int? = null,

    var machineId: Long? = null,
    
    @Column(length = 5000)
    var reportText: String? = null,

    var reportTemplateId: Long? = null,

    var pacsStudyUid: String? = null,

    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb")
    var pacsSeriesInfo: String? = null,

    var note: String? = null
) : SoftDeletableEntity()