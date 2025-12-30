package vn.vietlife.lisservice.business.system.service_lab_analyzer

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.entity.LisServiceLabAnalyzer
import java.util.*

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
                SELECT sla.labTestCode AS labTestCode
                FROM LisServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId 
                AND FUNCTION('concat', sla.serviceId, '', sla.parameterId) IN (:serviceId_parameterIdList)
    """
    )
    fun findAllByLabAnalyzerIdAndConcatServiceIdAndParameterIdIn(
        labAnalyzerId: UUID,
        serviceId_parameterIdList: List<String>
    ): List<String>

    fun findAllByLabAnalyzerIdAndServiceId(
        labAnalyzerId: UUID,
        serviceId: UUID,
    ): List<LisServiceLabAnalyzer>
}
