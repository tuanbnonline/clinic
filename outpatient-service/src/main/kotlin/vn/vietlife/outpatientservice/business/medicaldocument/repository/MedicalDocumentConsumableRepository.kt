package vn.vietlife.outpatientservice.business.medicaldocument.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocumentConsumable
import java.util.*

interface MedicalDocumentConsumableRepository : JpaRepository<MedicalDocumentConsumable, UUID> {
    fun findByMedicalDocumentId(medicalDocumentId: UUID): List<MedicalDocumentConsumable>
}