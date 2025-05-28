package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate

@Entity
@Table(name = "his_exam_nursing_prescription")
data class ExamNursingPrescriptionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examNursingDetailId: Long? = null,
    var pharmaType: Long? = null,
    var pharmaId: Long? = null,
    var storageId: String? = null,
    var unitId: Long? = null,
    var hasFee: Boolean? = false,
    var quantity: Int? = 0,
    var batchNumber: Long? = null,
    var expireDate: LocalDate? = null,
    var priceType: Long? = null,
    var price: Double? = null,
    var total: Double? = null
) : BaseEntity() {
}