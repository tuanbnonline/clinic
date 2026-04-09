package vn.vietlife.paraclinicalservice.lab.routine

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.RoutineServiceTestResult
import java.util.*

@Repository
interface RoutineServiceTestResultRepository : JpaRepository<RoutineServiceTestResult, UUID> {
    @Query(
        """
        SELECT 
            hsrh.id AS resultHeaderId,
            hsrh.code AS resultHeaderCode,
            hsrh.status AS resultHeaderStatus,
            hs.sid AS sid,
            hs.collected_at AS collectedAt,
            hp.code AS pid,
            hp.full_name AS patientName,
            hp.phone_number AS phoneNumber,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            NULL::uuid AS serviceId,
            NULL::text AS serviceName,
            hro.register_order_number AS registerOrderNumber,
            hro.reg_num AS registerCode,
            hro.register_id AS registerId
        FROM hms.service_result_header hsrh
        LEFT JOIN hms.specimen hs ON hs.register_order_id = hsrh.register_order_id AND hs.is_deleted = FALSE AND hs.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=hs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        WHERE 
             (coalesce(:#{#searchModel.toCollectedAt},null) is null or DATE(hs.collected_at) <= :#{#searchModel.toCollectedAt} )

            AND (coalesce(:#{#searchModel.fromCollectedAt},null) is null or DATE(hs.collected_at) >= :#{#searchModel.fromCollectedAt} )

            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )

            AND (coalesce(:#{#searchModel.sid},null) is null or lower(hs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )

            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )

            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )

            AND (coalesce(:#{#searchModel.resultHeaderCode},null) is null or lower(hsrh.code) like concat('%',lower(:#{#searchModel.resultHeaderCode}),'%') )

            AND (:#{#searchModel.serviceGroupCodes.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCodes} )

            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = :#{#searchModel.isOutService}
            AND hsrh.is_sent_out = :#{#searchModel.isOutService}
            AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
        ORDER BY hs.collected_at DESC 
    """, nativeQuery = true
    )
    fun searchTestResult(
        searchModel: RoutineTestResultLabSearch,
        pageable: Pageable
    ): Page<RoutineTestResultSearchResponse>


    fun findAllByResultHeaderId(resultHeaderId: UUID): List<RoutineServiceTestResult>
    fun findAllByResultHeaderIdIn(resultHeaderId: Collection<UUID>): List<RoutineServiceTestResult>
    fun findAllByIdIn(testIds: Collection<UUID>): List<RoutineServiceTestResult>

    @Modifying
    @Query(
        """
        UPDATE RoutineServiceTestResult SET isDeleted = TRUE
        WHERE resultHeaderId IN :resultHeaderIds
    """
    )
    fun softDeleteByResultHeaderIdIn(resultHeaderIds: List<UUID>)
}

@Component
class RoutineServiceTestResultJDBCTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {
    val SQLfindAllByResultHeaderId =
        """
        SELECT 
 		 hcstr.id AS testId,
		 ss.id AS serviceId,
		 ss.code AS serviceCode,
		 ss.name AS serviceName,
         ss.test_parameter AS testParameter,
		 hcstr.parameter_id AS parameterId,
		 ssp.parameter_code AS parameterCode,
		 ssp.parameter_name AS parameterName,
         ssp.order_num AS orderNum,
         hcstr.result_value AS resultValue,
		 hcstr.unit AS unit,
		 hcstr.type_data AS typeData,
         hcstr.reference_range AS referenceRange,
         hcstr.abnormal_flag AS abnormalFlag,
		 hcstr.status AS status,
         hst.id AS specimenTestId,
         hst.lab_analyzer_id AS labAnalyzerId
        FROM hms.routine_service_test_result hcstr
        JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
		JOIN system.service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
        JOIN hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        JOIN hms.specimen hs ON hcsrh.register_order_id = hs.register_order_id
        JOIN hms.specimen_test hst ON hs.sid = hst.sid AND ss.id = hst.service_id AND ssp.id = hst.parameter_id 
            AND hst.is_active = true and hst.is_deleted = false
		WHERE hcstr.result_header_id = :resultHeaderId AND hcstr.is_deleted = FALSE AND hcstr.is_active = TRUE
        ORDER BY 
              CASE WHEN ssp.order_num IS NULL THEN 1 ELSE 0 END,
                ssp.order_num, 
                hcstr.created_at
    """

    fun findAllByResultHeaderId(resultHeaderId: UUID): List<RoutineTestResultProjection> {
        return namedParameterJdbcTemplate.query(
            SQLfindAllByResultHeaderId,
            MapSqlParameterSource()
                .addValue("resultHeaderId", resultHeaderId),
            BeanPropertyRowMapper(
                RoutineTestResultProjection::class.java
            )
        )
    }


}