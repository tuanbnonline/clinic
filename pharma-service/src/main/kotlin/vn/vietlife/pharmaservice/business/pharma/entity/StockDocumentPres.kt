package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*

@Entity
@Table(name = "pharma_document_pres")
class StockDocumentPres(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var psdId: Long? = null,
    var prescriptionId: Long? = null,
    var doctorId: Long? = null,
    var registerId: Long? = null,
    var patientId: Long? = null,
    var examId: Long? = null,
) {
}