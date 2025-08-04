package vn.vietlife.outpatientservice.business.radiology.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDateTime

@Entity
@Table(name = "radiology_service_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class RadiologyServiceResult(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val resultHeaderId: Long? = null,

    val registerServiceId: Long? = null,

    val accessionNo: String? = null,

    val studyDatetime: LocalDateTime? = null,

    val modality: Long? = null,

    val imageCount: Int? = null,

    @Column(length = 5000)
    val reportText: String? = null,

    val reportTemplateId: Long? = null,

    val pacsStudyUid: String? = null,

    @Column(columnDefinition = "jsonb")
    val pacsSeriesInfo: String? = null,

    val note: String? = null
) : SoftDeletableEntity()