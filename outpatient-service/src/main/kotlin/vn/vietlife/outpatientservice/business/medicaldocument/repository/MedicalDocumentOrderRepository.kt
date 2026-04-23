package vn.vietlife.outpatientservice.business.medicaldocument.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocumentOrder
import java.util.*

interface MedicalDocumentOrderRepository : JpaRepository<MedicalDocumentOrder, UUID> {
    fun findByMedicalDocumentId(medicalDocumentId: UUID): List<MedicalDocumentOrder>
}
