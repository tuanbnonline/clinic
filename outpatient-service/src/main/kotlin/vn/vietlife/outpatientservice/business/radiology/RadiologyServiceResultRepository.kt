package vn.vietlife.outpatientservice.business.radiology

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyCompleteSearch
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyCompleteSearchProj
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyOrderResultSearch
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyOrderResultSearchResponse
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyServiceResultResponse
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyWaitingSearch
import vn.vietlife.outpatientservice.business.radiology.dto.RadiologyWaitingSearchResponse
import vn.vietlife.outpatientservice.business.radiology.entity.RadiologyServiceResult
import java.util.*

@Component
class RadiologyServiceResultJDBCTemplate(
    val jdbcTemplate: JdbcTemplate,
    val namedParameterJdbcTemplate: NamedParameterJdbcTemplate
) {
    val SQLFindDTOByServiceResultId: String = """
        SELECT
            hrsr.id AS serviceResultId,
            hrsr.image_count AS imageCount,
            hrsr.machine_id AS machineId,
            hrsr.report_text AS reportText,
            hrsr.report_template_id AS reportTemplateId,
            hrsr.study_datetime AS studyDatetime,
            hrsr.is_film_print AS isFilmPrint,
            hrsr.storage_external AS storageExternal,
            hr.code AS registerCode,
            hro.register_order_number AS registerOrderNumber,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.date_of_birth AS dateOfBirth,
            sdo.id AS deptOrder,
            sdo.name AS deptOrderName,
            hro.user_order AS userOrder,
            seo.full_name AS userOrderName,
            hro.created_at AS orderAt,
            hsrh.id AS resultHeaderId,
            hsrh.conclusion,
            hsrh.reported_by AS reportedBy,
            hsrh.signed_by AS signedBy,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            ssgt.code AS serviceGroupTypeCode,
            ss.id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            hr.request_type AS requestType,
            scr.name AS requestTypeName,
            sdsd.id AS deptService,
            sdsd.name AS deptServiceName,
            scsma.code AS machineGroupCode
        FROM hms.radiology_service_result hrsr
                 LEFT JOIN hms.service_result_header hsrh ON hsrh.id=hrsr.result_header_id AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
                 LEFT JOIN hms.register_service hrs ON hrs.id=hrsr.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
                 LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
                 LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                 LEFT JOIN system.sys_category ssgt ON ssgt.id=ssg.type_id AND ssgt.is_deleted = FALSE AND ssgt.is_active = TRUE
                 LEFT JOIN system.cls_service_machine scsm ON scsm.service_group_id = hrs.service_group_id AND scsm.service_id=hrs.service_id AND scsm.is_deleted = FALSE AND scsm.is_active = TRUE
                 LEFT JOIN system.sys_category scsma ON scsma.id=scsm.machine_group_id AND scsma.is_deleted =FALSE AND scsma.is_active = TRUE
                 LEFT JOIN hms.register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
                 LEFT JOIN system.sys_employee seo ON seo.id=hro.user_order AND seo.is_deleted = FALSE AND seo.is_active = TRUE
                 LEFT JOIN hms.register hr ON hr.id=hrs.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
                 LEFT JOIN system.sys_category scr ON scr.id=hr.request_type AND scr.is_deleted =FALSE AND scr.is_active = TRUE
                 LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
                 LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted =FALSE AND scg.is_active = TRUE
                 LEFT JOIN system.sys_department sdo ON sdo.id=hro.dept_order AND sdo.is_deleted = FALSE AND sdo.is_active = TRUE
                 LEFT JOIN system.sys_service_dept ssd ON ssd.service_id=hrs.service_id AND ssd.group_service_id=hrs.service_group_id AND ssd.is_deleted = FALSE AND ssd.is_active = TRUE
                 LEFT JOIN system.sys_department sdsd ON sdsd.id=hrs.dept_service AND sdsd.is_deleted = FALSE AND sdsd.is_active = TRUE
                 
        WHERE hrsr.id=? AND hrsr.is_deleted = FALSE AND hrsr.is_active = TRUE
    """

    fun findDTOByServiceResultId(serviceResultId: UUID): Optional<RadiologyServiceResultResponse> {
        val result = jdbcTemplate.query(
            SQLFindDTOByServiceResultId,
            BeanPropertyRowMapper(
                RadiologyServiceResultResponse::class.java
            ),
            serviceResultId
        ).firstOrNull()
        return Optional.ofNullable(result)
    }

}

@Repository
interface RadiologyServiceResultRepository : JpaRepository<RadiologyServiceResult, UUID> {
    @Query(
        """
        SELECT
            hrsr.id AS serviceResultId,
            hr.code AS registerCode,
            hro.register_order_number AS registerOrderNumber,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.date_of_birth AS dateOfBirth,
            sdo.id AS deptOrder,
            sdo.name AS deptOrderName,
            hro.created_at AS orderAt,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            ssgt.code AS serviceGroupTypeCode,
            ss.id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            hr.request_type AS requestType,
            scr.name AS requestTypeName,
            sdsd.id AS deptService,
            sdsd.name AS deptServiceName
        FROM hms.radiology_service_result hrsr
                 LEFT JOIN hms.register_service hrs ON hrs.id=hrsr.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
                 LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
                 LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                 LEFT JOIN system.sys_category ssgt ON ssgt.id=ssg.type_id AND ssgt.is_deleted = FALSE AND ssgt.is_active = TRUE
                 LEFT JOIN hms.register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
                 LEFT JOIN hms.register hr ON hr.id=hrs.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
                 LEFT JOIN system.sys_category scr ON scr.id=hr.request_type AND scr.is_deleted =FALSE AND scr.is_active = TRUE
                 LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
                 LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted =FALSE AND scg.is_active = TRUE
                 LEFT JOIN system.sys_department sdo ON sdo.id=hro.dept_order AND sdo.is_deleted = FALSE AND sdo.is_active = TRUE
                 LEFT JOIN system.sys_service_dept ssd ON ssd.service_id=hrs.service_id AND ssd.group_service_id=hrs.service_group_id  AND ssd.is_deleted = FALSE AND ssd.is_active = TRUE
                 LEFT JOIN system.sys_department sdsd ON sdsd.id=hrs.dept_service AND sdsd.is_deleted = FALSE AND sdsd.is_active = TRUE
        WHERE 
                 (coalesce(:#{#searchModel.registerCode},null) is null or lower(hr.code) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_DATE(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= TO_DATE(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD'))
                
                 AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= TO_DATE(:#{#searchModel.fromOrderAt}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hp.created_at <= TO_DATE(:#{#searchModel.toOrderAt}, 'YYYY-MM-DD'))
                
                AND (coalesce(:#{#searchModel.serviceGroupId},null) is null or hro.service_group_id =:#{#searchModel.serviceGroupId} )
                AND (coalesce(:#{#searchModel.deptOrder},null) is null or hro.dept_order =:#{#searchModel.deptOrder} )
                AND (coalesce(:#{#searchModel.requestType},null) is null or hr.request_type =:#{#searchModel.requestType} )
                AND (coalesce(:#{#searchModel.deptService},null) is null or hrs.dept_order =:#{#searchModel.deptService} )
                
                AND ssgt.code=:serviceTypeCode AND hrsr.is_deleted = FALSE AND hrsr.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchWaiting(
        serviceTypeCode: String,
        searchModel: RadiologyWaitingSearch,
        pageable: Pageable
    ): Page<RadiologyWaitingSearchResponse>

    @Query(
        """
        SELECT
            hrsr.id AS serviceResultId,
            hsrh.id AS resultHeaderId,
            hr.code AS registerCode,
            hro.register_order_number AS registerOrderNumber,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.date_of_birth AS dateOfBirth,
            sdo.id AS deptOrder,
            sdo.name AS deptOrderName,
            hro.created_at AS orderAt,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            ssgt.code AS serviceGroupTypeCode,
            ss.id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            hr.request_type AS requestType,
            scr.name AS requestTypeName,
            sdsd.id AS deptService,
            sdsd.name AS deptServiceName
        FROM hms.radiology_service_result hrsr
                 LEFT JOIN hms.service_result_header hsrh ON hsrh.id=hrsr.result_header_id AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
                 LEFT JOIN hms.register_service hrs ON hrs.id=hrsr.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
                 LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
                 LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                 LEFT JOIN system.sys_category ssgt ON ssgt.id=ssg.type_id AND ssgt.is_deleted = FALSE AND ssgt.is_active = TRUE
                 LEFT JOIN hms.register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
                 LEFT JOIN hms.register hr ON hr.id=hrs.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
                 LEFT JOIN system.sys_category scr ON scr.id=hr.request_type AND scr.is_deleted =FALSE AND scr.is_active = TRUE
                 LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
                 LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted =FALSE AND scg.is_active = TRUE
                 LEFT JOIN system.sys_department sdo ON sdo.id=hro.dept_order AND sdo.is_deleted = FALSE AND sdo.is_active = TRUE
                 LEFT JOIN system.sys_service_dept ssd ON ssd.service_id=hrs.service_id AND ssd.group_service_id=hrs.service_group_id  AND ssd.is_deleted = FALSE AND ssd.is_active = TRUE
                 LEFT JOIN system.sys_department sdsd ON sdsd.id=hrs.dept_service AND sdsd.is_deleted = FALSE AND sdsd.is_active = TRUE
        WHERE 
                 (coalesce(:#{#searchModel.registerCode},null) is null or lower(hr.code) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_DATE(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= TO_DATE(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD'))
                
                 AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= TO_DATE(:#{#searchModel.fromOrderAt}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hp.created_at <= TO_DATE(:#{#searchModel.toOrderAt}, 'YYYY-MM-DD'))
                
                AND (coalesce(:#{#searchModel.serviceGroupId},null) is null or hro.service_group_id =:#{#searchModel.serviceGroupId} )
                AND (coalesce(:#{#searchModel.deptOrder},null) is null or hro.dept_order =:#{#searchModel.deptOrder} )
                AND (coalesce(:#{#searchModel.requestType},null) is null or hr.request_type =:#{#searchModel.requestType} )
                AND (coalesce(:#{#searchModel.deptService},null) is null or hrs.dept_order =:#{#searchModel.deptService} )
                
                AND ssgt.code=:serviceTypeCode AND hsrh.status=CAST(:resultHeaderStatus AS hms.cls_service_result_header_status) AND hrsr.is_deleted = FALSE AND hrsr.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchComplete(
        serviceTypeCode: String,
        resultHeaderStatus: String,
        searchModel: RadiologyCompleteSearch,
        pageable: Pageable
    ): Page<RadiologyCompleteSearchProj>


    @Query(
        """
        SELECT
            hrsr.id AS serviceResultId,
            hr.code AS registerCode,
            hro.register_order_number AS registerOrderNumber,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.date_of_birth AS dateOfBirth,
            sdo.id AS deptOrder,
            sdo.name AS deptOrderName,
            hro.created_at AS orderAt,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            ssgt.code AS serviceGroupTypeCode,
            ss.id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            hr.request_type AS requestType,
            scr.name AS requestTypeName,
            sdsd.id AS deptService,
            sdsd.name AS deptServiceName
        FROM hms.cls_radiology_service_result hrsr
                 LEFT JOIN hms.register_service hrs ON hrs.id=hrsr.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
                 LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
                 LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                 LEFT JOIN system.sys_category ssgt ON ssgt.id=ssg.type_id AND ssgt.is_deleted = FALSE AND ssgt.is_active = TRUE
                 LEFT JOIN hms.register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
                 LEFT JOIN hms.register hr ON hr.id=hrs.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
                 LEFT JOIN system.sys_category scr ON scr.id=hr.request_type AND scr.is_deleted =FALSE AND scr.is_active = TRUE
                 LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
                 LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted =FALSE AND scg.is_active = TRUE
                 LEFT JOIN system.sys_department sdo ON sdo.id=hro.dept_order AND sdo.is_deleted = FALSE AND sdo.is_active = TRUE
                 LEFT JOIN system.sys_service_dept ssd ON ssd.service_id=hrs.service_id AND ssd.group_service_id=hrs.service_group_id  AND ssd.is_deleted = FALSE AND ssd.is_active = TRUE
                 LEFT JOIN system.sys_department sdsd ON sdsd.id=hrs.dept_service AND sdsd.is_deleted = FALSE AND sdsd.is_active = TRUE
        WHERE 
                 (coalesce(:#{#searchModel.registerCode},null) is null or lower(hr.code) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                
                 AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= TO_DATE(:#{#searchModel.fromOrderAt}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hp.created_at <= TO_DATE(:#{#searchModel.toOrderAt}, 'YYYY-MM-DD'))
                
                AND (coalesce(:#{#searchModel.deptOrder},null) is null or hro.dept_order =:#{#searchModel.deptOrder} )
                AND (coalesce(:#{#searchModel.userOrder},null) is null or hro.user_order =:#{#searchModel.userOrder} )
                
                AND ssgt.code=:serviceTypeCode AND hrsr.is_deleted = FALSE AND hrsr.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchOrderResult(
        serviceTypeCode: String,
        searchModel: RadiologyOrderResultSearch,
        pageable: Pageable
    ): List<RadiologyOrderResultSearchResponse>
}