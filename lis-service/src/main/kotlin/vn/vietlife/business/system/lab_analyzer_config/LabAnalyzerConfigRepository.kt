package vn.vietlife.business.system.lab_analyzer_config

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.business.system.entity.LabAnalyzerConfig
import java.util.*

interface LabAnalyzerConfigProj {
    val id: UUID?
    val labAnalyzerId: UUID?
    val labAnalyzerName: String?
    val labAnalyzerLisCode: String?
    val port: String?
    val dataBit: Int?
    val parity: String?
    val bitRate: Int?
    val stopBit: String?
    val dtr: Boolean?
    val rts: Boolean?
    val siteId: UUID?
}

@Repository
interface LabAnalyzerConfigRepository : JpaRepository<LabAnalyzerConfig, UUID> {
    @Query(
        """
            SELECT 
                la.name AS labAnalyzerName,
                la.codeLis AS labAnalyzerLisCode,
                lac.id AS id,
                lac.labAnalyzerId AS labAnalyzerId,
                la.siteId AS siteId,
                lac.port AS port,
                lac.dataBit AS dataBit,
                lac.parity AS parity,
                lac.bitRate AS bitRate,
                lac.stopBit AS stopBit,
                lac.isDtr AS dtr,
                lac.isRts AS rts
            FROM LabAnalyzerConfig lac
            LEFT JOIN LabAnalyzer la ON la.id = lac.labAnalyzerId
            WHERE la.siteId = :siteId
    """
    )
    fun findAllBySiteId(siteId: UUID, pageable: Pageable): List<LabAnalyzerConfigProj>
}
