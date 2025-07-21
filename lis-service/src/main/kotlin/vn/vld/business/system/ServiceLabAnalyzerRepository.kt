package vn.vld.business.system

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vld.entity.system.ServiceLabAnalyzer


interface ParameterId_LabTestCode {
    val parameterId: Long?
    val labTestCode: String?
}

@Repository
interface ServiceLabAnalyzerRepository : JpaRepository<ServiceLabAnalyzer, Long> {
    @Query(
        """
                SELECT sla.parameterId AS parameterId  ,sla.labTestCode AS labTestCode
                FROM ServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId AND sla.labTestCode IN (:labTestCodes)
    """
    )
    fun findAllByLabAnalyzerIdAndLabTestCodeIn(
        labAnalyzerId: Long,
        labTestCodes: List<String>
    ): List<ParameterId_LabTestCode>

    @Query(
        """
                SELECT sla.parameterId AS parameterId  ,sla.labTestCode AS labTestCode
                FROM ServiceLabAnalyzer sla 
                WHERE sla.labAnalyzerId = :labAnalyzerId AND sla.parameterId IN (:parameterIds)
    """
    )
    fun findAllByParameterIdInAndLabAnalyzerId(
        parameterIds: List<Long>,
        labAnalyzerId: Long
    ): List<ParameterId_LabTestCode>
}
