package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.form.payload.projection.medicaldocument.MedicalDocumentReportProjection
import java.util.*

interface MedicalDocumentReportRepository : JpaRepository<PrintReportEntity, UUID> {
    @Query(
        """
        SELECT md.* FROM hms.medical_document md WHERE md.id = :medicalDocumentId
    """, nativeQuery = true
    )
    fun findMedicalDocumentGeneral(medicalDocumentId: UUID): MedicalDocumentReportProjection?
}