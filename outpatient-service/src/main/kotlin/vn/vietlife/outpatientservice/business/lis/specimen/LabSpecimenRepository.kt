package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.entity.Specimen
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.HBUTestResultSearch
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.TestResultSearchResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.SpecimenReceptionResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.WaitingTestSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.WaitingTestSearchResponse
import java.util.*

@Repository
interface LabSpecimenRepository : JpaRepository<Specimen, UUID> {

    @Query(
        """
        SELECT 
            clsp.sid AS sid,
            hr.code AS registerCode,
            hp.full_name AS patientName,
            hro.register_order_number AS registerOrderNumber,
            hro.is_out_service AS outService,
            hro.scope AS scope,
            hro.created_at AS orderAt,
            hro.id AS deptOrder,
            sd_dept_order.name AS deptOrderName,
            hro.id AS userOrder,
            se.full_name AS userOrderName,
            hro.dept_service AS deptService,
            sd_dept_service.name AS deptServiceName,
            ssg.name AS serviceGroupName,
            clsp.collected_at AS collectedAt
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=clsp.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_department  sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted = FALSE AND sd_dept_order.is_active = TRUE
        LEFT JOIN system.sys_employee se ON se.id=hro.user_order AND se.is_deleted = FALSE AND se.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN system.sys_department sd_dept_service ON sd_dept_service.id=hro.dept_service AND sd_dept_service.is_deleted = FALSE AND sd_dept_service.is_active = TRUE
        WHERE
                (coalesce(:#{#searchModel.sid},null) is null or lower(clsp.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
            
            AND (coalesce(:#{#searchModel.fromDateOrder},null) is null or DATE (clsp.order_at) >= :#{#searchModel.fromDateOrder} )
            AND (coalesce(:#{#searchModel.toDateOrder},null) is null or DATE (clsp.order_at) <= :#{#searchModel.toDateOrder} )
            
            AND (coalesce(:#{#searchModel.serviceGroupId},null) is null or hro.service_group_id = :#{#searchModel.serviceGroupId} )
            AND (:#{#searchModel.deptOrders.isEmpty()} = TRUE OR hro.dept_order IN :#{#searchModel.deptOrders})
            AND (coalesce(:#{#searchModel.requestType},null) is null or hr.request_type = :#{#searchModel.requestType} )
            AND (coalesce(:#{#searchModel.scope},null) is null or hro.scope = :#{#searchModel.scope} )
            AND clsp.status = 'NEW'
            AND clsp.is_deleted = false
            AND clsp.is_active = true
            AND hro.service_group_id IN (
                SELECT DISTINCT sssd.group_service_id FROM system.sys_service_dept sssd
                WHERE sssd.dept_id IN :#{#searchModel.deptServices} AND sssd.site_id=:#{#searchModel.siteId} AND sssd.is_deleted = FALSE AND sssd.is_active = TRUE 
            )
        ORDER BY hro.created_at ASC 
    """, nativeQuery = true
    )
    fun searchWaitingTest(searchModel: WaitingTestSearch, pageable: Pageable): Page<WaitingTestSearchResponse>

    @Query(
        """
        SELECT 
            clsp.sid AS sid,
            hro.reg_num AS registerCode,
            hp.code AS pid,
            hp.full_name AS patientName,
            scg.name AS gender,
            hp.year_of_birth  AS yearOfBirth,
            hp.phone_number AS phoneNumber,
            hp.full_address AS fullAddress,
            heo.preliminary_diagnosis  AS diagnosis,
            hro.dept_order AS deptBy,
            sd_dept_order.name AS deptName,
            hro.user_order AS orderBy,
            se_user_order.full_name AS orderName,
            clsp.order_at AS orderAt,
            clsp.collected_by AS collectedBy,
            se_collected_by.full_name AS collectedName,
            clsp.collected_at AS collectedAt
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.exam_overview heo ON heo.exam_id=hro.exam_id AND heo.is_deleted = FALSE AND heo.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_department sd_dept_order ON sd_dept_order.id=hro.dept_order AND sd_dept_order.is_deleted = FALSE AND sd_dept_order.is_active = TRUE
        LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted = FALSE AND scg.is_active = TRUE
        LEFT JOIN system.sys_employee se_user_order ON se_user_order.id=hro.user_order AND se_user_order.is_deleted = FALSE AND se_user_order.is_active = TRUE
        LEFT JOIN system.sys_employee se_collected_by ON se_collected_by.id=clsp.collected_by AND se_collected_by.is_deleted = FALSE AND se_collected_by.is_active = TRUE
        WHERE clsp.sid=:sid AND clsp.is_deleted = FALSE AND clsp.is_active = TRUE
    """, nativeQuery = true
    )
    fun findSpecimenReception(sid: String): Optional<SpecimenReceptionResponse>

    fun findBySid(sid: String): Optional<Specimen>

    @Query(
        """
        SELECT 
            hsrh.id AS resultHeaderId,
            clsp.sid AS sid,
            hp.code AS pid,
            ssg.code AS serviceGroupCode,
            hp.full_name AS patientName,
            hro.register_order_number AS registerOrderNumber
        FROM hms.specimen clsp
        LEFT JOIN hms.service_result_header hsrh ON hsrh.register_order_id=clsp.register_order_id AND hsrh.is_deleted = FALSE AND hsrh.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        
        WHERE 
            (coalesce(:#{#searchModel.sid},null) is null or lower(clsp.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
            AND (:#{#searchModel.serviceGroupCode.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCode} )
            
            AND (coalesce(:#{#searchModel.toCollectedDate},null) is null or DATE(clsp.collected_at) <= :#{#searchModel.toCollectedDate} )
            AND (coalesce(:#{#searchModel.fromCollectedDate},null) is null or DATE(clsp.collected_at) >= :#{#searchModel.fromCollectedDate} )
            AND (coalesce(:#{#searchModel.resultHeaderStatus},null) is null or hsrh.status =CAST(:#{#searchModel.resultHeaderStatus} AS hms.cls_service_result_header_status)  )
            AND hro.is_out_service = :#{#searchModel.isOutService}
            AND clsp.is_deleted = FALSE AND clsp.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse>
    fun findByRegisterOrderId(registerOrderId: UUID): Optional<Specimen>
}
