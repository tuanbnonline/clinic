package vn.vietlife.lisservice.business.system.service_lab_analyzer

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.system.entity.LisServiceLabAnalyzer
import java.util.*


interface ServiceId_ParameterId_LabTestCode {
    val serviceId: UUID?
    val parameterId: UUID?
    val labTestCode: String?
}

@Repository
interface ServiceLabAnalyzerRepository : JpaRepository<LisServiceLabAnalyzer, UUID> {
    @Query(
        """
                FROM LisServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId AND sla.labTestCode IN (:labTestCodes)
    """
    )
    fun findAllByLabAnalyzerIdAndLabTestCodeIn(
        labAnalyzerId: UUID,
        labTestCodes: Collection<String>
    ): List<LisServiceLabAnalyzer>

    @Query(
        """
                SELECT sla.parameterId AS parameterId  ,sla.labTestCode AS labTestCode
                FROM LisServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId 
                AND FUNCTION('concat', sla.serviceId, '', sla.parameterId) IN (:serviceId_parameterIdList)
    """
    )
    fun findAllByLabAnalyzerIdAndConcatServiceIdAndParameterIdIn(
        labAnalyzerId: UUID,
        serviceId_parameterIdList: List<String>
    ): List<ServiceId_ParameterId_LabTestCode>

    fun findAllByLabAnalyzerIdAndServiceId(
        labAnalyzerId: UUID,
        serviceId: UUID,
    ): List<LisServiceLabAnalyzer>
}
