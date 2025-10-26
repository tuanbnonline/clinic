package vn.vietlife.reportservice.paraclinical.repository

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.ResultHeaderProjection
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.RoutineServiceParameterTestResultProjection
import java.util.*

@Component
class LabJdbcClient(val jdbcClient: JdbcClient) {
    val SQLfindPrintResultHeaderByResultHeaderId =
        """
            SELECT hsrh.id AS resultHeaderId,
                    hsrh.code AS resultHeaderCode,
                    hsrh.register_order_id AS registerOrderId,
                    se_signed_by.full_name AS signedName,
                    hsrh.signed_at AS signedAt,
                    se_reported_by.full_name AS reportedName,
                    hsrh.reported_at AS reportedAt,

                    sss.name AS siteName,
                    sss.full_add AS siteAddress,
                    sss.phone_number AS sitePhone,
                    sss.website,
                    sss.email AS siteEmail,

                    hr.code AS registerCode,
                    hr.full_address AS address,

                    hp.code AS pid,
                    hp.full_name AS patientName,
                    hp.date_of_birth AS dateOfBirth,
                    sc_gender.name AS gender,
                    heo.preliminary_diagnosis
            FROM hms.service_result_header hsrh
            LEFT JOIN system.sys_employee se_signed_by ON se_signed_by.id=hsrh.signed_by AND se_signed_by.is_deleted = FALSE AND se_signed_by.is_active = TRUE
            LEFT JOIN system.sys_employee se_reported_by ON se_reported_by.id=hsrh.reported_by AND se_reported_by.is_deleted = FALSE AND se_reported_by.is_active = TRUE
            LEFT JOIN hms.register_order hro ON hro.id=hsrh.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
            LEFT JOIN hms.register hr ON hr.id=hro.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
            LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
            LEFT JOIN system.sys_category sc_gender ON sc_gender.id=hp.gender AND sc_gender.is_deleted = FALSE AND sc_gender.is_active = TRUE
            LEFT JOIN hms.exam_overview heo ON heo.exam_id=hro.exam_id AND heo.is_deleted = FALSE AND heo.is_active = TRUE
            LEFT JOIN system.sys_site sss ON sss.id=hr.site_id AND sss.is_deleted = FALSE AND sss.is_active = TRUE
            WHERE hsrh.id = ? AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
            """

    fun findPrintResultHeaderByResultHeaderId(resultHeaderId: UUID): Optional<ResultHeaderProjection> {
        return jdbcClient.sql(SQLfindPrintResultHeaderByResultHeaderId).param(resultHeaderId)
            .query(ResultHeaderProjection::class.java).optional()
    }


    val SQLfindAllRoutineServiceTestAllByResultHeaderId =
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
         hcstr.result_value AS resultValue,
		 hcstr.unit AS unit,
		 hcstr.type_data AS typeData,
         hcstr.reference_range AS referenceRange,
         hcstr.abnormal_flag AS abnormalFlag,
		 hcstr.status AS status,
         hcp.lab_analyzer_id AS labAnalyzerId
        FROM hms.service_test_result hcstr
		
        LEFT JOIN system.sys_service ss ON ss.id=hcstr.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE 
		LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
		LEFT JOIN system.service_parameter ssp ON ssp.id=hcstr.parameter_id AND ssp.is_deleted = FALSE AND ssp.is_active = TRUE
        
        LEFT JOIN  hms.service_result_header hcsrh ON hcsrh.id=hcstr.result_header_id AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
        LEFT JOIN hms.specimen hcp ON hcp.register_order_id=hcsrh.register_order_id AND hcp.is_deleted = FALSE AND hcp.is_active = TRUE
		WHERE hcstr.result_header_id = ?
    """

    fun findAllRoutineServiceTestResultAllByResultHeaderId(resultHeaderId: UUID): List<RoutineServiceParameterTestResultProjection> {
        return jdbcClient.sql(SQLfindAllRoutineServiceTestAllByResultHeaderId).param(resultHeaderId)
            .query(RoutineServiceParameterTestResultProjection::class.java).list()
    }

    val SQLfindFirstSpecimenByRegisterOrderId =
        """
        SELECT * FROM hms.specimen WHERE register_order_id = ? AND is_deleted = FALSE AND is_active = TRUE
    """
    fun findFirstSpecimenByRegisterOrderId(registerOrderId: UUID): Optional<Map<String, Any>> {
        return jdbcClient.sql(SQLfindFirstSpecimenByRegisterOrderId).param(registerOrderId)
            .query(Map::class.java).optional() as Optional<Map<String, Any>>
    }
}