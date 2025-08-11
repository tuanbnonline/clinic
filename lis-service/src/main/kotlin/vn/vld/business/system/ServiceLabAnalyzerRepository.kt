package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vld.entity.system.LisServiceLabAnalyzer
import java.util.*


interface ParameterId_LabTestCode {
    val parameterId: UUID?
    val labTestCode: String?
}

@Repository
interface ServiceLabAnalyzerRepository : JpaRepository<LisServiceLabAnalyzer, UUID> {
    @Query(
        """
                SELECT sla.parameterId AS parameterId  ,sla.labTestCode AS labTestCode
                FROM LisServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId AND sla.labTestCode IN (:labTestCodes)
    """
    )
    fun findAllByLabAnalyzerIdAndLabTestCodeIn(
        labAnalyzerId: UUID,
        labTestCodes: List<String>
    ): List<ParameterId_LabTestCode>

    @Query(
        """
                SELECT sla.parameterId AS parameterId  ,sla.labTestCode AS labTestCode
                FROM LisServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId AND sla.parameterId IN (:parameterIds)
    """
    )
    fun findAllByParameterIdInAndLabAnalyzerId(
        parameterIds: List<UUID>,
        labAnalyzerId: UUID
    ): List<ParameterId_LabTestCode>
}
