package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryReportResponse
import vn.vietlife.paraclinicalservice.business.entity.SurgeryReport
import java.util.*

interface SurgeryReportRepository : JpaRepository<SurgeryReport, UUID> {
    @Query(
        """
        select sr.*
        from hms.surgery_report sr
        where sr.service_result_procedure_id = :serviceResultProcedureId
    """, nativeQuery = true
    )
    fun findFirstByRegisterServiceId(serviceResultProcedureId: UUID): SurgeryReportResponse?
}