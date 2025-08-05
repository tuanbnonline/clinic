package vn.vietlife.outpatientservice.business.radiology

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.radiology.entity.RadiologyServiceResult



@Repository
interface RadiologyServiceResultRepository : JpaRepository<RadiologyServiceResult, Long> {
    @Query(
        """
        SELECT
            hr.code AS registerCode,
            hro.register_order_number AS registerOrderNumber,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.date_of_birth AS dateOfBirth,
            ssd.id AS deptOrder,
            ssd.name AS deptOrderName,
            hro.created_at AS orderAt,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode,
            ssg.name AS serviceGroupName,
            ss.id AS serviceId,
            ss.code AS serviceCode,
            ss.name AS serviceName,
            hr.request_type AS requestType,
            scr.name AS requestTypeName,
            ssd.id AS deptService,
            ssd.name AS deptServiceName
        FROM hms.cls_radiology_service_result hrsr
                 LEFT JOIN hms.his_register_service hrs ON hrs.id=hrsr.register_service_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
                 LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
                 LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
                 LEFT JOIN hms.hms_register_order hro ON hro.id=hrs.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
                 LEFT JOIN hms.his_register hr ON hr.id=hrs.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
                 LEFT JOIN system.sys_category scr ON scr.id=hr.request_type AND scr.is_deleted =FALSE AND scr.is_active = TRUE
                 LEFT JOIN hms.his_patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
                 LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted =FALSE AND scg.is_active = TRUE
                 LEFT JOIN system.sys_department sd ON sd.id=hro.dept_order AND sd.is_deleted = FALSE AND sd.is_active = TRUE
                 LEFT JOIN system.sys_service_dept ssd ON ssd.id=hrs.dept_service AND ssd.is_deleted = FALSE AND ssd.is_active = TRUE
        WHERE hrsr.is_deleted = FALSE AND hrsr.is_active = TRUE
                AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hr.code) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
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
    """, nativeQuery = true
    )
    fun searchWaiting(
        searchModel: RadiologyWaitingSearch,
        pageable: Pageable
    ): Page<RadiologyWaitingSearchResponse>
}