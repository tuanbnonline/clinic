package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.lab.entity.Specimen
import vn.vietlife.paraclinicalservice.lab.routine.RoutineTestResultSearch
import vn.vietlife.paraclinicalservice.lab.routine.TestResultSearchResponse
import vn.vietlife.paraclinicalservice.lab.screen.specimen_receiption.SpecimenReceptionResponse
import java.util.*

@Repository
interface SpecimenRepository : JpaRepository<Specimen, UUID> {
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
            hsrh.code AS resultHeaderCode,
            clsp.sid AS sid,
            hp.code AS pid,
            hsrh.service_group_id AS serviceGroupId,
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
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(unaccent(hp.full_name)) like concat('%',lower(unaccent(:#{#searchModel.patientName})),'%') )
            AND (:#{#searchModel.serviceGroupCode.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCode} )
            
            AND (coalesce(:#{#searchModel.toCollectedDate},null) is null or DATE(clsp.collected_at) <= :#{#searchModel.toCollectedDate} )
            AND (coalesce(:#{#searchModel.fromCollectedDate},null) is null or DATE(clsp.collected_at) >= :#{#searchModel.fromCollectedDate} )
            AND (:#{#searchModel.resultHeaderStatuses.length == 0 } = TRUE 
                        OR hsrh.status = ANY(CAST(:#{#searchModel.resultHeaderStatuses} AS hms.cls_service_result_header_status[]))
                    )
            AND hro.is_out_service = :#{#searchModel.isOutService}
            AND clsp.is_deleted = FALSE AND clsp.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchTestResult(searchModel: RoutineTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse>
    fun findByRegisterOrderId(registerOrderId: UUID): Optional<Specimen>

    @Query(
        """
        SELECT name FROM system.sys_category WHERE id=:categoryId
    """, nativeQuery = true
    )
    fun findSampleTypeNameByCategoryId(categoryId: UUID): Optional<String>
}
