package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "pharma_document_pres")
class StockDocumentPres(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var psdId: UUID? = null,
    var prescriptionId: UUID? = null,
    var doctorId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var examId: Long? = null,
) {
}