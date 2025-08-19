package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ExamNursingStatusEnumType
import vn.vietlife.core.constant.ExamNursingStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "exam_nursing")
data class ExamNursingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var doctorId: UUID? = null,
    var level: UUID? = null,
    var note: String? = null,
    @Type(ExamNursingStatusEnumType::class)
    @Column(columnDefinition = "hms.exam_nursing_status")
    var status: ExamNursingStatus? = ExamNursingStatus.NOT_CARED,
) : BaseEntity() {
    constructor(registerId: UUID, examId: UUID, examNursing: ExamNursingResponse) : this(
        id = null,
        registerId = registerId,
        examId = examId,
        doctorId = examNursing.doctorId,
        level = examNursing.level,
        note = examNursing.note,
        status = examNursing.status
    )
}