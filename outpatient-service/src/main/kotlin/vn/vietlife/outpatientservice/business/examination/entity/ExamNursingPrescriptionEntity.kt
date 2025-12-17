package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_nursing_prescription")
data class ExamNursingPrescriptionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examNursingDetailId: UUID? = null,
    var pharmaType: UUID? = null,
    var pharmaId: UUID? = null,
    var storageId: String? = null,
    var unitId: UUID? = null,
    var hasFee: Boolean? = false,
    var quantity: Int? = 0,
    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var priceType: UUID? = null,
    var price: Double? = null,
    var total: Double? = null,
) : BaseEntity()