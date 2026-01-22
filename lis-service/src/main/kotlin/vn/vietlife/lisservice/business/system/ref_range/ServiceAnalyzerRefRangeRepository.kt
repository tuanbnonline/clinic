package vn.vietlife.lisservice.business.system.ref_range

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.entity.ServiceAnalyzerRefRange
import java.util.*

@Repository
interface ServiceAnalyzerRefRangeRepository : JpaRepository<ServiceAnalyzerRefRange, UUID> {
    fun findAllByParameterIdIn(parameterIds: Set<UUID?>): List<ServiceAnalyzerRefRange>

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
            WHERE sp.service_id = :serviceId AND sp.site_id = :siteId
            ORDER BY sp.parameter_code, sp.order_num ASC NULLS LAST
        """, nativeQuery = true
    )
    fun findAllByServiceIdAndSiteId(serviceId: UUID, siteId: UUID, pageable: Pageable): Page<ServiceAnalyzerRefRange>

    @Modifying
    @Query(
        """
        UPDATE ServiceAnalyzerRefRange SET isDeleted = TRUE
        WHERE serviceId = :serviceId AND parameterId = :parameterId
    """
    )
    fun softDeleteServiceParameterByParameterId(serviceId: UUID, parameterId: UUID)

    @Query(
        """
        SELECT  sarr.id AS labAnalyzerId,
                m.code_lis,
                m.name AS labAnalyzerName,
        FROM system.lis_service_analyzer_ref_range sarr
        JOIN system.sys_machine m ON m.id = sarr.lab_analyzer_id AND m.is_active = TRUE AND m.is_deleted = FALSE
        WHERE sarr.service_id = :serviceId
    """, nativeQuery = true
    )
    fun findAllAnalyzerByServiceId(serviceId: UUID): List<ServiceAnalyzerResponse>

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
            sp.service_id 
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

}