package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "pharma_document_pres")
class StockDocumentPres(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var psdId: UUID? = null,
    var prescriptionId: UUID? = null,
    var doctorId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var examId: UUID? = null,
)