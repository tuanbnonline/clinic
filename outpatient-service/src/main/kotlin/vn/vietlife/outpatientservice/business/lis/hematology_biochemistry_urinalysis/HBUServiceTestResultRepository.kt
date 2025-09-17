package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.HBUServiceTestResult
import java.util.*

@Repository
interface HBUServiceTestResultRepository : JpaRepository<HBUServiceTestResult, UUID> {
    fun findAllByResultHeaderId(resultHeaderId: UUID): List<HBUServiceTestResult>
    fun findAllByIdIn(testIds: Collection<UUID>): List<HBUServiceTestResult>
}

@Component
class HBUServiceTestResultJDBCTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {
    val SQLfindAllProjByResultHeaderId =
        """
        SELECT 
 		 hcstr.id AS testId,
		 ss.id AS serviceId,
		 ss.code AS serviceCode,
		 ss.name AS serviceName,
         ss.test_parameter AS testParameter,
		 ssg.id AS serviceGroupId,
		 ssg.code AS serviceGroupCode,
		 ssg.name AS serviceGroupName,
		 ssp.id AS parameterId,
		 ssp.parameter_code AS parameterCode,
		 ssp.parameter_name AS parameterName,
         hcstr.result_value AS resultValue,
		 hcstr.unit AS unit,
		 hcstr.type_data AS typeData,
         hcstr.reference_range AS referenceRange,
         hcstr.abnormal_flag AS abnormalFlag,
		 hcstr.status AS status,
         sla.id AS labAnalyzerId,
         sla.name AS labAnalyzerName
        FROM hms.service_test_result hcstr
		
        LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
		LEFT JOIN system.cls_service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
        
        LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hcsrh.register_order_id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
        LEFT JOIN system.sys_machine sla ON sla.id=hcp.lab_analyzer_id AND sla.is_deleted = FALSE AND sla.is_active = TRUE
		WHERE hcstr.result_header_id =:resultHeaderId
    """

    fun findAllProjByResultHeaderId(resultHeaderId: UUID): List<ServiceParameterTestResultProjection> {
        return namedParameterJdbcTemplate.query(
            SQLfindAllProjByResultHeaderId,
            MapSqlParameterSource()
                .addValue("resultHeaderId", resultHeaderId),
            BeanPropertyRowMapper(
                ServiceParameterTestResultProjection::class.java
            )
        )
    }


    val SQLfindAllByTestId =
        """
        SELECT 
 		 hcstr.id AS testId,
		 ss.id AS serviceId,
		 ss.code AS serviceCode,
		 ss.name AS serviceName,
         ss.test_parameter AS testParameter,
		 ssg.id AS serviceGroupId,
		 ssg.code AS serviceGroupCode,
		 ssg.name AS serviceGroupName,
		 ssp.id AS parameterId,
		 ssp.parameter_code AS parameterCode,
		 ssp.parameter_name AS parameterName,
		 ssp.unit AS unit,
		 ssp.type_data AS typeData,
		 hcstr.status AS status
 
        FROM hms.service_test_result hcstr
		
        LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
		LEFT JOIN system.cls_service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
		WHERE hcstr.id IN (:testIds)
    """

    fun findAllByTestId(testIds: List<UUID>): List<ServiceParameterTestResultProjection> {
        return namedParameterJdbcTemplate.query(
            SQLfindAllByTestId,
            MapSqlParameterSource()
                .addValue("testIds", testIds),
            BeanPropertyRowMapper(
                ServiceParameterTestResultProjection::class.java
            )
        )
    }
}