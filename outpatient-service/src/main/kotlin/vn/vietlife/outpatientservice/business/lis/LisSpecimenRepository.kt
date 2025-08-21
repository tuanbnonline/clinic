package vn.vietlife.outpatientservice.business.lis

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
interface LisSpecimenRepository : JpaRepository<Specimen, UUID> {
    @Query(
        """
        SELECT 
            clsp.sid AS sid,
            hro.reg_num AS registerCode,
            hp.full_name AS patientName,
            hro.created_at AS orderAt,
            sc.id AS deptOrder,
            sc.name AS deptName,
            se.id AS orderBy,
            se.full_name AS orderName,
            ssg.name AS serviceGroupName,
            clsp.collected_at AS collectedAt
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_category  sc ON sc.id=hro.dept_order AND sc.is_deleted = FALSE AND sc.is_active = TRUE
        LEFT JOIN system.sys_employee se ON se.id=clsp.collected_by AND se.is_deleted = FALSE AND se.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        WHERE
                (COALESCE(:#{#searchModel.sid}, NULL) IS NULL OR LOWER(clsp.sid) ILIKE LOWER(CONCAT('%', :#{#searchModel.sid}, '%')))
            AND (COALESCE(:#{#searchModel.registerCode}, NULL) IS NULL OR LOWER(hro.reg_num) ILIKE LOWER(CONCAT('%', :#{#searchModel.registerCode}, '%')))
            AND (COALESCE(:#{#searchModel.pid}, NULL) IS NULL OR LOWER(hp.code) ILIKE LOWER(CONCAT('%', :#{#searchModel.pid}, '%')))
            AND (COALESCE(:#{#searchModel.patientName}, NULL) IS NULL OR LOWER(hp.full_name) ILIKE LOWER(CONCAT('%', :#{#searchModel.patientName}, '%')))
            
            AND (COALESCE(:#{#searchModel.fromDateOfBirth}, NULL) IS NULL OR hp.date_of_birth >= :#{#searchModel.fromDateOfBirth})
            AND (COALESCE(:#{#searchModel.toDateOfBirth}, NULL) IS NULL OR hp.date_of_birth <= :#{#searchModel.toDateOfBirth})
            
            AND (COALESCE(:#{#searchModel.fromDateOrder}, NULL) IS NULL OR clsp.order_at >= :#{#searchModel.fromDateOrder})
            AND (COALESCE(:#{#searchModel.toDateOrder}, NULL) IS NULL OR clsp.order_at <= :#{#searchModel.toDateOrder})
            
            AND (COALESCE(:#{#searchModel.serviceGroupId}, NULL) IS NULL OR hro.service_group_id = :#{#searchModel.serviceGroupId})
            AND (COALESCE(:#{#searchModel.deptOrder}, NULL) IS NULL OR hro.dept_order = :#{#searchModel.deptOrder})
            AND (COALESCE(:#{#searchModel.requestType}, NULL) IS NULL OR hr.request_type = :#{#searchModel.requestType})
            AND clsp.is_deleted = false
            AND clsp.is_active = true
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
            scd.id AS deptBy,
            scd.name AS deptName,
            se.id AS orderBy,
            se.full_name AS orderName,
            clsp.order_at AS orderAt,
            se.id AS collectedBy,
            se.full_name AS collectedName,
            clsp.collected_at AS collectedAt
        FROM hms.specimen clsp
        LEFT JOIN hms.register hr ON hr.id=clsp.register_id AND hr.is_deleted = FALSE AND hr.is_active = TRUE
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.exam_overview heo ON heo.exam_id=hro.exam_id AND heo.is_deleted = FALSE AND heo.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_category scd ON scd.id=hro.dept_order AND scd.is_deleted = FALSE AND scd.is_active = TRUE
        LEFT JOIN system.sys_category scg ON scg.id=hp.gender AND scg.is_deleted = FALSE AND scg.is_active = TRUE
        LEFT JOIN system.sys_employee se ON se.id=clsp.collected_by AND se.is_deleted = FALSE AND se.is_active = TRUE
        WHERE clsp.sid= :sid AND clsp.is_deleted = FALSE AND clsp.is_active = TRUE
    """, nativeQuery = true
    )
    fun findSpecimenReception(sid: String): Optional<SpecimenReceptionResponse>

    fun findBySid(sid: String): Optional<Specimen>

    @Query(
        """
        SELECT 
            clsp.sid AS sid,
            hp.code AS pid,
            ssg.code AS serviceGroupCode,
            hp.full_name AS patientName,
            hro.register_order_number AS registerOrderNumber
        FROM hms.specimen clsp
        LEFT JOIN hms.register_order hro ON hro.id=clsp.register_order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        LEFT JOIN hms.patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        
        WHERE 
            (COALESCE(:#{#searchModel.sid}, NULL) IS NULL OR LOWER(clsp.sid) ILIKE LOWER(CONCAT('%', :#{#searchModel.sid}, '%')))
            AND (COALESCE(:#{#searchModel.patientName}, NULL) IS NULL OR LOWER(hp.full_name) ILIKE LOWER(CONCAT('%', :#{#searchModel.patientName}, '%')))
            AND (:#{#searchModel.serviceGroupCode.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCode})
            
            AND (COALESCE(:#{#searchModel.toCollectedDate}, NULL) IS NULL OR hp.date_of_birth <= :#{#searchModel.toCollectedDate})
            AND (COALESCE(:#{#searchModel.fromCollectedDate}, NULL) IS NULL OR hp.date_of_birth >= :#{#searchModel.fromCollectedDate})
            
            AND clsp.is_deleted = FALSE AND clsp.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable): Page<TestResultSearchResponse>
    fun findByRegisterOrderId(registerOrderId: UUID): Optional<Specimen>
}
