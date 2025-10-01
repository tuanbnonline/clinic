package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenTest
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.ServiceParameterTestResult
import java.util.*

@Repository
interface SpecimenTestRepository : JpaRepository<SpecimenTest, UUID> {
    fun findAllBySid(sid: String): List<SpecimenTest>

    @Query(
        """
            FROM SpecimenTest st 
            WHERE st.sid=:sid
            AND COALESCE(CAST(st.serviceId AS string),'')|| COALESCE(CAST(st.parameterId AS string),'') IN :serviceIdParameterIdList
        """
    )
    fun findAllBySidAndConcatServiceIdAndParameterIdIn(
        sid: String,
        serviceIdParameterIdList: List<String>
    ): List<SpecimenTest>

    fun findAllBySidAndServiceId(sid: String, serviceId: UUID): List<SpecimenTest>

    @Query(
        """
            FROM SpecimenTest st 
            WHERE COALESCE(CAST(st.sid AS string),'')|| COALESCE(CAST(st.serviceId AS string),'') IN :sidServiceIdList
        """
    )
    fun findAllByConcatSidAndServiceIdIn(sidServiceIdList: List<String>): List<SpecimenTest>
}

@Component
class LabSpecimenTestJDBCTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {
    val SQLfindAllByRegisterOrderId =
        """
            SELECT 
                 hst.id AS testId,
                 hst.sid AS sid,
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
                 hst.status AS status,
                 sla.id AS labAnalyzerId,
                 sla.name AS labAnalyzerName
            FROM hms.specimen_test hst
            
            LEFT JOIN system.sys_service ss ON ss.id=hst.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
            LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE AND ssg.code IN ('XNHH','XNNT','XNSH','XNGPB','XNVS','XNTBH')
            LEFT JOIN system.cls_service_parameter ssp ON ssp.id=hst.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
            LEFT JOIN hms.specimen hcp ON hcp.sid=hst.sid AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
            LEFT JOIN system.sys_machine sla ON sla.id=hcp.lab_analyzer_id AND sla.is_deleted = FALSE AND sla.is_active = TRUE
            WHERE hcp.register_order_id=:registerOrderId
    """

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceParameterTestResult> {
        return namedParameterJdbcTemplate.query(
            SQLfindAllByRegisterOrderId,
            MapSqlParameterSource()
                .addValue("registerOrderId", registerOrderId),
            BeanPropertyRowMapper(
                ServiceParameterTestResult::class.java
            )
        )
    }
}
