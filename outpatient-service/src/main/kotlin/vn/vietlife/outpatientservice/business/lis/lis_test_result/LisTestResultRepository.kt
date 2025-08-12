package vn.vietlife.outpatientservice.business.lis.lis_test_result

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.CompleteServiceSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.CompleteServiceSearchResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OtherResultSearchResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OtherTestResultSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OutServiceSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OutServiceSearchResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.TestResultHistorySearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.TestResultHistorySearchResponse

@Repository
interface LisTestResultRepository : JpaRepository<ServiceResultHeader, Long> {
    @Query(
        """
           SELECT
                hp.code AS pid,
                hp.full_name AS patientName,
                hp.year_of_birth AS yearOfBirth,
                scgd.name AS gender,
                scd.id AS deptBy,
                scd.name AS deptName,
                seo.id AS orderBy,
                seo.full_name AS orderName,
                hcs.order_at AS orderAt,
                hro.reg_num AS registerCode,
                hro.register_order_number AS registerOrderNumber,
                hro.is_out_service AS isOutService,
                hcs.sid,
                hcs.collected_by AS collectedBy,
                sec.full_name AS collectedName,
                hcs.collected_at AS collectedAt,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy
            FROM hms.cls_service_result_header csrh
            LEFT JOIN hms.cls_specimen hcs ON hcs.register_order_id=csrh.register_order_id AND hcs.is_deleted=FALSE AND hcs.is_active=TRUE
            LEFT JOIN hms.hms_register_order hro ON hro.id=csrh.register_order_id AND hro.is_deleted=FALSE AND hro.is_active=TRUE
            LEFT JOIN system.sys_category scd ON scd.id=csrh.dept_order AND scd.is_deleted=FALSE AND scd.is_active=TRUE
            LEFT JOIN system.sys_employee seo ON seo.id=hro.user_order AND seo.is_deleted=FALSE AND seo.is_active=TRUE
            LEFT JOIN system.sys_employee sec ON sec.id=hcs.collected_by AND sec.is_deleted=FALSE AND sec.is_active=TRUE
            LEFT JOIN system.sys_employee sesh ON sesh.id=csrh.signed_by AND sesh.is_deleted=FALSE AND sesh.is_active=TRUE
            LEFT JOIN hms.his_patient hp ON hp.id=hro.patient_id AND hp.is_deleted=FALSE AND hp.is_active=TRUE
            LEFT JOIN system.sys_category scgd ON scgd.id=hp.gender AND scgd.is_deleted=FALSE AND scgd.is_active=TRUE
            WHERE
                (coalesce(:#{#searchModel.sid},null) is null or lower(hcs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
                AND (coalesce(:#{#searchModel.registerCode},null) is null or lower(hro.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                AND (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.orderName},null) is null or lower(seo.full_name) like concat('%',lower(:#{#searchModel.orderName}),'%') )
                AND csrh.is_deleted = false
                AND csrh.is_active = true
            ORDER BY csrh.signed_at DESC
        """, nativeQuery = true
    )
    fun searchTestResultHistory(
        searchModel: TestResultHistorySearch,
        pageable: Pageable
    ): Page<TestResultHistorySearchResponse>

    @Query(
        """
               SELECT
                hp.code AS pid,
                hp.full_name AS patientName,
                hp.date_of_birth AS dateOfBirth,
                hcs.order_at AS orderAt,
                scd_hro.id AS deptOrder,
                scd_hro.name AS deptOrderName,
                hro.register_order_number AS registerOrderNumber,
                hcs.sid,
                ss.id AS serviceId,
                ss.code AS serviceCode,
                ss.name AS serviceName,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy,
                sesh.name AS signedName
          FROM hms.his_register_service hrs
             LEFT JOIN  hms.cls_service_result_header csrh ON csrh.register_order_id=hrs.register_order_id AND csrh.is_deleted=FALSE AND csrh.is_active=TRUE
             LEFT JOIN hms.cls_specimen hcs ON hcs.register_order_id=csrh.register_order_id AND hcs.is_deleted=FALSE AND hcs.is_active=TRUE
             LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted=FALSE AND ss.is_active=TRUE  
             LEFT JOIN system.sys_service_group ssg ON ssg.id=hrs.service_group_id AND ssg.is_deleted=FALSE AND ssg.is_active=TRUE
             LEFT JOIN hms.hms_register_order hro ON hro.id=csrh.register_order_id AND hro.is_deleted=FALSE AND hro.is_active=TRUE
             LEFT JOIN system.sys_category scd_csrh ON scd_csrh.id=csrh.dept_order AND scd_csrh.is_deleted=FALSE AND scd_csrh.is_active=TRUE
             LEFT JOIN system.sys_category scd_hro ON scd_hro.id=hro.dept_order AND scd_hro.is_deleted=FALSE AND scd_hro.is_active=TRUE
             LEFT JOIN system.sys_employee seo ON seo.id=hro.user_order AND seo.is_deleted=FALSE AND seo.is_active=TRUE
             LEFT JOIN system.sys_employee sec ON sec.id=hcs.collected_by AND sec.is_deleted=FALSE AND sec.is_active=TRUE
             LEFT JOIN system.sys_employee sesh ON sesh.id=csrh.signed_by AND sesh.is_deleted=FALSE AND sesh.is_active=TRUE
             LEFT JOIN hms.his_patient hp ON hp.id=hro.patient_id AND hp.is_deleted=FALSE AND hp.is_active=TRUE
             LEFT JOIN system.sys_category scgd ON scgd.id=hp.gender AND scgd.is_deleted=FALSE AND scgd.is_active=TRUE
            WHERE  
                (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
                AND (coalesce(:#{#searchModel.sid},null) is null or lower(hcs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_DATE(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= TO_DATE(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD'))
                
                 AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= TO_DATE(:#{#searchModel.fromOrderAt}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hp.created_at <= TO_DATE(:#{#searchModel.toOrderAt}, 'YYYY-MM-DD'))
                
                AND (coalesce(:#{#searchModel.serviceGroupCode},null) is null or lower(ssg.code) like concat('%',lower(:#{#searchModel.serviceGroupCode}),'%') )
                AND (coalesce(:#{#searchModel.deptOrder},null) is null or hro.dept_order =:#{#searchModel.deptOrder} )
              
                AND hrs.is_deleted=FALSE AND hrs.is_active=TRUE AND csrh.status=CAST(:resultHeaderStatus AS AS hms.cls_service_result_header_status)
            ORDER BY csrh.signed_at DESC
        """, nativeQuery = true
    )
    fun searchCompleteService(
        searchModel: CompleteServiceSearch,
        resultHeaderStatus: String,
        pageable: Pageable
    ): Page<CompleteServiceSearchResponse>

    @Query(
        """
            SELECT
                hp.code AS pid,
                hp.full_name AS patientName,
                hp.date_of_birth AS dateOfBirth,
                hcs.order_at AS orderAt,
                scd_hro.id AS deptOrder,
                scd_hro.name AS deptName,
                hro.register_order_number AS registerOrderNumber,
                hcs.sid,
                csrh.signed_at AS signedAt,
                csrh.signed_by AS signedBy,
                sesh.name AS signedName,
                hro.is_out_service AS isOutService
          FROM hms.cls_service_result_header csrh
             LEFT JOIN hms.cls_specimen hcs ON hcs.register_order_id=csrh.register_order_id AND hcs.is_deleted=FALSE AND hcs.is_active=TRUE  
             LEFT JOIN system.sys_service_group ssg ON ssg.id=csrh.service_group_id AND ssg.is_deleted=FALSE AND ssg.is_active=TRUE
             LEFT JOIN hms.hms_register_order hro ON hro.id=csrh.register_order_id AND hro.is_deleted=FALSE AND hro.is_active=TRUE
             LEFT JOIN system.sys_category scd_csrh ON scd_csrh.id=csrh.dept_order AND scd_csrh.is_deleted=FALSE AND scd_csrh.is_active=TRUE
             LEFT JOIN system.sys_category scd_hro ON scd_hro.id=hro.dept_order AND scd_hro.is_deleted=FALSE AND scd_hro.is_active=TRUE
             LEFT JOIN system.sys_employee seo ON seo.id=hro.user_order AND seo.is_deleted=FALSE AND seo.is_active=TRUE
             LEFT JOIN system.sys_employee sec ON sec.id=hcs.collected_by AND sec.is_deleted=FALSE AND sec.is_active=TRUE
             LEFT JOIN system.sys_employee sesh ON sesh.id=csrh.signed_by AND sesh.is_deleted=FALSE AND sesh.is_active=TRUE
             LEFT JOIN hms.his_patient hp ON hp.id=hro.patient_id AND hp.is_deleted=FALSE AND hp.is_active=TRUE
             LEFT JOIN system.sys_category scgd ON scgd.id=hp.gender AND scgd.is_deleted=FALSE AND scgd.is_active=TRUE
            WHERE  
                (coalesce(:#{#searchModel.pid},null) is null or lower(hp.code) like concat('%',lower(:#{#searchModel.pid}),'%') )
                AND (coalesce(:#{#searchModel.sid},null) is null or lower(hcs.sid) like concat('%',lower(:#{#searchModel.sid}),'%') )
                AND (coalesce(:#{#searchModel.patientName},null) is null or lower(hp.full_name) like concat('%',lower(:#{#searchModel.patientName}),'%') )
                AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hro.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
                
                AND (coalesce(:#{#searchModel.fromDateOfBirth}, null) IS NULL OR hp.date_of_birth >= TO_DATE(:#{#searchModel.fromDateOfBirth}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.toDateOfBirth}, null) IS NULL OR hp.date_of_birth <= TO_DATE(:#{#searchModel.toDateOfBirth}, 'YYYY-MM-DD'))
                
                 AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hro.created_at >= TO_DATE(:#{#searchModel.fromOrderAt}, 'YYYY-MM-DD'))
                AND (coalesce(:#{#searchModel.fromOrderAt}, null) IS NULL OR hp.created_at <= TO_DATE(:#{#searchModel.toOrderAt}, 'YYYY-MM-DD'))
                
                AND (coalesce(:#{#searchModel.serviceGroupCode},null) is null or lower(ssg.code) like concat('%',lower(:#{#searchModel.serviceGroupCode}),'%') )
                AND (coalesce(:#{#searchModel.deptOrder},null) is null or hro.dept_order =:#{#searchModel.deptOrder} )
              
                AND hro.is_out_service = TRUE AND csrh.is_deleted=FALSE AND csrh.is_active=TRUE 
            ORDER BY csrh.signed_at DESC
        """, nativeQuery = true
    )
    fun searchOutService(
        searchModel: OutServiceSearch,
        pageable: Pageable
    ): Page<OutServiceSearchResponse>


    @Query(
        """
        SELECT
            hrs.register_order_number AS registerOrderNumber,
            hp.id AS pid,
            hp.full_name AS patientName,
            ss.id AS serviceId,
            ss.name AS serviceName,
            ssg.id AS serviceGroupId,
            ssg.code AS serviceGroupCode
        FROM hms.cls_service_result_header hcsrh
        LEFT JOIN hms.his_register_service hrs ON hrs.register_order_id=hcsrh.register_order_id AND hrs.is_deleted = FALSE AND hrs.is_active = TRUE
        LEFT JOIN hms.his_patient hp ON hp.id=hrs.patient_id AND hp.is_deleted = FALSE AND hp.is_active = TRUE
        LEFT JOIN system.sys_service ss ON ss.id=hrs.service_id AND ss.is_deleted = FALSE AND ss.is_active = TRUE
        LEFT JOIN system.sys_service_group ssg ON ssg.id=ss.service_group_id AND ssg.is_deleted = FALSE AND ssg.is_active = TRUE
        WHERE 
            (coalesce(:#{#searchModel.registerCode},null) is null or lower(hrs.reg_num) like concat('%',lower(:#{#searchModel.registerCode}),'%') )
            AND (coalesce(:#{#searchModel.registerOrderNumber},null) is null or lower(hcsrh.register_order_number) like concat('%',lower(:#{#searchModel.registerOrderNumber}),'%') )
            AND (:#{#searchModel.serviceGroupCode.isEmpty()} OR ssg.code IN :#{#searchModel.serviceGroupCode} )
            AND hcsrh.is_deleted = FALSE AND hcsrh.is_active = TRUE
    """, nativeQuery = true
    )
    fun searchServiceResult(searchModel: OtherTestResultSearch, pageable: Pageable): Page<OtherResultSearchResponse>
}
