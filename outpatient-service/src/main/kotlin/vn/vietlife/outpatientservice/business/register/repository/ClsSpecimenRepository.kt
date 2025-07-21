package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.dto.request.WaitingTestSearch
import vn.vietlife.outpatientservice.business.register.dto.response.projection.WaitingTestSearchProjection
import vn.vietlife.outpatientservice.business.register.entity.cls.ClsSpecimen

@Repository
interface ClsSpecimenRepository : JpaRepository<ClsSpecimen, Long> {
    @Query(
        """
        SELECT 
            clsp.sid AS sid,
            hro.reg_num AS registerCode
            hp.full_name AS patientName,
            hro.created_at AS orderCreatedAt,
            sc.name AS deptName,
            su.full_name AS orderName,
            ssg.name AS serviceGroupName,
            clsp.collected_at AS collectedAt
        FROM hms.cls_specimen clsp
        LEFT JOIN hms.hms_register hr ON hr.id=clsp.register_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.hms_register_order hro ON hro.id=clsp.order_id AND hro.is_deleted = FALSE AND hro.is_active = TRUE
        LEFT JOIN hms.hms_patient hp ON hp.id=hro.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_category  sc ON sc.id=hro.dept_order AND sc.is_deleted = FALSE AND sc.is_active = TRUE
        LEFT JOIN system.sys_user su ON su.id=hro.user_order AND sc.is_deleted = FALSE AND sc.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=hro.service_group_id AND sc.is_deleted = FALSE AND sc.is_active = TRUE
        WHERE
            (coalesce(:#{#searchModel.sid},null) is null or clsp.sid = :#{#searchModel.sid} )
            AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.patientCode},null) is null or hp.code = :#{#searchModel.patientCode} )
            AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
            
            AND (coalesce(:#{#searchModel.fromDateOfBirth},null) is null or hp.date_of_birth >= :#{#searchModel.fromDateOfBirth} )
            AND (coalesce(:#{#searchModel.toDateOfBirth},null) is null or hp.date_of_birth <= :#{#searchModel.toDateOfBirth} )
            
            AND (coalesce(:#{#searchModel.fromDateOrder},null) is null or clsp.order_at >= :#{#searchModel.fromDateOrder} )
            AND (coalesce(:#{#searchModel.toDateOrder},null) is null or clsp.order_at <= :#{#searchModel.toDateOrder} )
            
            AND (coalesce(:#{#searchModel.serviceGroupId},null) is null or hro.service_group_id = :#{#searchModel.serviceGroupId} )
            AND (coalesce(:#{#searchModel.deptOrder},null) is null or hro.dept_order = :#{#searchModel.deptOrder} )
            AND (coalesce(:#{#searchModel.requestType},null) is null or hr.request_type = :#{#searchModel.requestType} )
            AND p.is_deleted = false
            AND p.is_active = true
    """, nativeQuery = true
    )
    fun searchWaitingTest(searchModel: WaitingTestSearch, pageable: Pageable): Page<WaitingTestSearchProjection>
}
