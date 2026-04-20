package vn.vietlife.outpatientservice.business.medicaldocument.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocumentPrescription
import java.util.*

interface MedicalDocumentPrescriptionRepository : JpaRepository<MedicalDocumentPrescription, UUID> {
    fun findByMedicalDocumentId(medicalDocumentId: UUID): List<MedicalDocumentPrescription>
}