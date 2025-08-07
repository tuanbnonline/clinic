package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ExamNursingStatusEnumType
import vn.vietlife.core.constant.ExamNursingStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_nursing")
data class ExamNursingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var doctorId: Long? = null,
    var level: Long? = null,
    var note: String? = null,
    @Type(ExamNursingStatusEnumType::class)
    @Column(columnDefinition = "exam_nursing_status")
    var status: ExamNursingStatus? = ExamNursingStatus.NOT_CARED,
) : BaseEntity() {
    constructor(registerId: Long, examId: Long, examNursing: ExamNursingResponse) : this(
        id = null,
        registerId = registerId,
        examId = examId,
        doctorId = examNursing.doctorId,
        level = examNursing.level,
        note = examNursing.note,
        status = examNursing.status
    )
}