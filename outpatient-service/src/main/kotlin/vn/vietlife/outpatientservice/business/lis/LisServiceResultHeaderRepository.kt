package vn.vietlife.outpatientservice.business.lis

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OtherResultSearchResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OtherTestResultSearch
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultHeader
import java.util.*

@Repository
interface LisServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, Long> {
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
    fun searchOtherTestResult(searchModel: OtherTestResultSearch, pageable: Pageable): Page<OtherResultSearchResponse>
    fun findByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
}
