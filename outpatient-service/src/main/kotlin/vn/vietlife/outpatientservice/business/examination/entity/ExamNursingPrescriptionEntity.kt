package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "his_exam_nursing_prescription")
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
    var batchNumber: Long? = null,
    var expireDate: LocalDate? = null,
    var priceType: UUID? = null,
    var price: Double? = null,
    var total: Double? = null
) : BaseEntity() {
}