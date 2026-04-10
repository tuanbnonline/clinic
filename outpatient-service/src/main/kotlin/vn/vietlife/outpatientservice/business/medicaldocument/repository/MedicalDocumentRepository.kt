package vn.vietlife.outpatientservice.business.medicaldocument.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocument
import java.util.*

interface MedicalDocumentRepository: JpaRepository<MedicalDocument, UUID> {
    fun findBySiteIdAndRegisterIdAndPatientId(siteId: String, registerId: UUID, patientId: UUID): MedicalDocument?


}