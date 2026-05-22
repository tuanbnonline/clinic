package vn.vietlife.lisservice.business.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.lis.LisTypeConnect
import vn.vietlife.lisservice.business.system.entity.LabAnalyzerConfig
import java.util.*

interface LabAnalyzerConfigProj {
    val id: UUID?
    val labAnalyzerId: UUID?
    val labAnalyzerCode: String?
    val labAnalyzerName: String?
    val labAnalyzerLisCode: String?
    val typeConnect: LisTypeConnect?
    val ip: String?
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
                lac.id AS id,
                la.code AS labAnalyzerCode,
                la.name AS labAnalyzerName,
                la.code_lis AS labAnalyzerLisCode,
                lac.lab_analyzer_id AS labAnalyzerId,
                la.site_id AS siteId,
                lac.type_connect,
                lac.ip,
                lac.port AS port,
                lac.data_bit AS dataBit,
                lac.parity AS parity,
                lac.bit_rate AS bitRate,
                lac.stop_bit AS stopBit,
                lac.is_dtr AS dtr,
                lac.is_rts AS rts
            FROM system.lis_lab_config lac
            LEFT JOIN system.sys_machine la ON la.id = lac.lab_analyzer_id AND la.is_active=TRUE AND la.is_deleted=FALSE 
            WHERE la.site_id = :siteId AND lac.is_active=TRUE AND lac.is_deleted=FALSE 
    """, nativeQuery = true
    )
    fun findAllBySiteId(siteId: UUID, pageable: Pageable): Page<LabAnalyzerConfigProj>

    fun findByLabAnalyzerIdAndIsActiveTrueAndIsDeletedFalse(machineId: UUID): LabAnalyzerConfig?
    fun existsByLabAnalyzerIdAndIsActiveTrueAndIsDeletedFalse(machineId: UUID): Boolean
}
