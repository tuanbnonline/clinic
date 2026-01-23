package vn.vietlife.lisservice.business.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.dto.AnalyzerProjection
import vn.vietlife.lisservice.business.dto.ParameterHostCodeProjection
import vn.vietlife.lisservice.business.dto.ServiceParameterProjection
import vn.vietlife.lisservice.business.dto.ServiceParameterTypeDataProjection
import vn.vietlife.lisservice.business.entity.ServiceAnalyzerRefRange
import java.util.UUID

@Repository
interface ServiceAnalyzerRefRangeRepository : JpaRepository<ServiceAnalyzerRefRange, UUID> {

    @Query(
        """
            SELECT sarr.* FROM system.lis_service_analyzer_ref_range sarr
            JOIN system.service_parameter sp ON sp.id = sarr.parameter_id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
            WHERE (sarr.parameter_id, sarr.service_id) IN (
              SELECT *
              FROM unnest(:parameterIds, :serviceIds)
            ) AND sarr.lab_analyzer_id = :labAnalyzerId AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
        """, nativeQuery = true
    )
    fun findAllByLabAnalyzerIdAndUnnestParameterIdAndServiceIdIn(
        labAnalyzerId: UUID,
        parameterIds: List<UUID>,
        serviceIds: List<UUID>
    ): List<ServiceAnalyzerRefRange>

    @Query(
        """
            SELECT sarr.* FROM system.lis_service_analyzer_ref_range sarr
            JOIN system.service_parameter sp ON sp.id = sarr.parameter_id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
            WHERE sp.service_id = :serviceId AND sp.site_id = :siteId AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
               AND (:#{#labAnalyzerIds.isEmpty()} OR sarr.lab_analyzer_id IN :#{#labAnalyzerIds} )
            ORDER BY sarr.lab_analyzer_id, sp.order_num ASC NULLS LAST
        """, nativeQuery = true
    )
    fun findAllByServiceIdAndSiteId(
        serviceId: UUID,
        labAnalyzerIds: List<UUID>,
        siteId: UUID,
        pageable: Pageable
    ): Page<ServiceAnalyzerRefRange>

    @Modifying
    @Query(
        """
        UPDATE ServiceAnalyzerRefRange SET isDeleted = TRUE
        WHERE id = :id
    """
    )
    fun softDeleteById(id: UUID)

    @Query(
        """
        SELECT DISTINCT sarr.lab_analyzer_id AS id,
                m.code_lis,
                m.name
        FROM system.lis_service_analyzer_ref_range sarr
        JOIN system.sys_machine m ON m.id = sarr.lab_analyzer_id AND m.is_active = TRUE AND m.is_deleted = FALSE
        WHERE sarr.service_id = :serviceId
    """, nativeQuery = true
    )
    fun findAllAnalyzerByServiceId(serviceId: UUID, pageable: Pageable): Page<AnalyzerProjection>

    @Query(
        """
        SELECT sp.id AS parameterId,
        sp.type_data FROM system.service_parameter sp
            WHERE (sp.id, sp.service_id) IN (
              SELECT *
              FROM unnest(:parameterIds, :serviceIds)
            ) AND sp.is_active = TRUE AND sp.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun findAllTypeDataByUnnestParameterIdAndServiceIdIn(
        parameterIds: List<UUID>,
        serviceIds: List<UUID>
    ): List<ServiceParameterTypeDataProjection>

    @Query(
        """
        SELECT 
            sp.id AS parameterId,
            sp.parameter_code,
            sp.parameter_name,
            sp.service_id,
            sp.type_data,
            sp.order_num
         FROM system.service_parameter sp
        WHERE sp.id IN :parameterIds AND sp.is_active = TRUE AND sp.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun findAllServiceParameterByParameterIn(
        parameterIds: Collection<UUID>,
    ): List<ServiceParameterProjection>

    @Query(
        """
                FROM ServiceAnalyzerRefRange sarr 
                WHERE sarr.labAnalyzerId = :labAnalyzerId AND sarr.hostCode IN (:hostCodes)
    """
    )
    fun findAllByLabAnalyzerIdAndHostCodeIn(labAnalyzerId: UUID, hostCodes: Set<String>): List<ServiceAnalyzerRefRange>

    @Query(
        """
            SELECT sarr.host_code FROM system.lis_service_analyzer_ref_range sarr
            JOIN system.service_parameter sp ON sp.id = sarr.parameter_id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
            WHERE (sarr.parameter_id, sarr.service_id) IN (
              SELECT *
              FROM unnest(:parameterIds, :serviceIds)
            ) AND sarr.lab_analyzer_id = :labAnalyzerId AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
        """, nativeQuery = true
    )
    fun findAllHostCodeByLabAnalyzerIdAndUnnestParameterIdAndServiceIdIn(
        labAnalyzerId: UUID,
        parameterIds: List<UUID>,
        serviceIds: List<UUID>
    ): List<String>

    @Query(
        """
        SELECT m.id,m.code_lis
        FROM system.sys_machine m
        WHERE m.id IN :labAnalyzerIds AND m.is_active = TRUE AND m.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun findAllAnalyzerByLabAnalyzerId(labAnalyzerIds: Collection<UUID>): List<AnalyzerProjection>
    fun countByParameterId(parameterId: UUID): Long
    @Query("""
        SELECT sarr.id AS serviceAnalyzerRefId,
        sarr.parameter_id,
        sp.parameter_name,
        sp.parameter_code,
        sarr.host_code
        FROM system.lis_service_analyzer_ref_range sarr
        JOIN system.service_parameter sp ON sp.id = sarr.parameter_id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
        WHERE sarr.service_id = :serviceId AND sarr.lab_analyzer_id = :labAnalyzerId AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
    """, nativeQuery = true)
    fun findAllHostCodeByServiceIdAndLabAnalyzerId(serviceId: UUID, labAnalyzerId: UUID, pageable: Pageable) : Page<ParameterHostCodeProjection>

}