package vn.vietlife.paraclinicalservice.lab.routine

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.RoutineServiceTestResult
import java.util.*

@Repository
interface RoutineServiceTestResultRepository : JpaRepository<RoutineServiceTestResult, UUID> {
    fun findAllByResultHeaderId(resultHeaderId: UUID): List<RoutineServiceTestResult>
    fun findAllByResultHeaderIdIn(resultHeaderId: Collection<UUID>): List<RoutineServiceTestResult>
    fun findAllByIdIn(testIds: Collection<UUID>): List<RoutineServiceTestResult>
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
         hcp.lab_analyzer_id AS labAnalyzerId
        FROM hms.routine_service_test_result hcstr
		
        LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
		LEFT JOIN system.service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
        
        LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hcsrh.register_order_id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
		WHERE hcstr.result_header_id =:resultHeaderId
    """

    fun findAllByResultHeaderId(resultHeaderId: UUID): List<RoutineServiceParameterTestResultProjection> {
        return namedParameterJdbcTemplate.query(
            SQLfindAllByResultHeaderId,
            MapSqlParameterSource()
                .addValue("resultHeaderId", resultHeaderId),
            BeanPropertyRowMapper(
                RoutineServiceParameterTestResultProjection::class.java
            )
        )
    }
}