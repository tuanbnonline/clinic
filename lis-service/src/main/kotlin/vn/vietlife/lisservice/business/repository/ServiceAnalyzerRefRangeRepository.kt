package vn.vietlife.lisservice.business.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.lisservice.business.dto.AnalyzerProjection
import vn.vietlife.lisservice.business.dto.ParameterHostCodeProjection
import vn.vietlife.lisservice.business.entity.ServiceAnalyzerRefRange
import java.util.*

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
        parameterIds: Array<UUID>,
        serviceIds: Array<UUID>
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
                m.code,
                m.code_lis,
                m.name
        FROM system.lis_service_analyzer_ref_range sarr
        JOIN system.sys_machine m ON m.id = sarr.lab_analyzer_id AND m.is_active = TRUE AND m.is_deleted = FALSE
        WHERE sarr.service_id IN :serviceIds AND sarr.siteId =:siteId AND m. AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun findAllAnalyzerByServiceIdIn(
        serviceIds: Collection<UUID>,
        siteId: UUID,
        pageable: Pageable
    ): Page<AnalyzerProjection>


    @Query(
        """
            SELECT sarr.* FROM system.lis_service_analyzer_ref_range sarr
            JOIN system.service_parameter sp ON sp.id = sarr.parameter_id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
            WHERE (sarr.parameter_id, sarr.service_id) IN (
              SELECT *
              FROM unnest(:parameterIds, :serviceIds)
            ) AND sarr.lab_analyzer_id = :labAnalyzerId AND sarr.host_code IN (:hostCodes)
            AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
        """, nativeQuery = true
    )
    fun findAllHostCodeByLabAnalyzerIdAndUnnestParameterIdAndServiceIdAndHostCodeIn(
        labAnalyzerId: UUID,
        parameterIds: Array<UUID>,
        serviceIds: Array<UUID>,
        hostCodes: Collection<String>
    ): List<ServiceAnalyzerRefRange>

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
    fun findAllHostCodeByLabAnalyzerIdAndUnnestParameterIdAndServiceId(
        labAnalyzerId: UUID,
        parameterIds: Array<UUID>,
        serviceIds: Array<UUID>
    ): List<String>

    fun countByParameterId(parameterId: UUID): Long

    @Query(
        """
        SELECT sarr.id AS serviceAnalyzerRefId,
        sarr.parameter_id,
        sp.parameter_name,
        sp.parameter_code,
        sarr.host_code
        FROM system.lis_service_analyzer_ref_range sarr
        JOIN system.service_parameter sp ON sp.id = sarr.parameter_id AND sp.is_active = TRUE AND sp.is_deleted = FALSE
        WHERE sarr.service_id = :serviceId AND sarr.lab_analyzer_id = :labAnalyzerId AND sarr.is_active = TRUE AND sarr.is_deleted = FALSE
    """, nativeQuery = true
    )
    fun findAllHostCodeByServiceIdAndLabAnalyzerId(
        serviceId: UUID,
        labAnalyzerId: UUID,
        pageable: Pageable
    ): Page<ParameterHostCodeProjection>

    fun findAllByLabAnalyzerIdAndServiceIdIn(
        labAnalyzerId: UUID,
        serviceIds: List<UUID>
    ): List<ServiceAnalyzerRefRange>
}